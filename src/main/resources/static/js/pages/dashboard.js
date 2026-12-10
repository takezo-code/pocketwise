import { api, query } from '../api.js';
import { categoryChart, evolutionChart, planChart, savingsRateChart } from '../charts.js';
import { currentMonth, emptyState, formatMonth, formatShortDate, h, money, monthPicker, pageHead } from '../ui.js';
import { openPaymentDialog, statusBadge } from './fixed.js';

function pocket(balance) {
    const available = Math.max(Number(balance.available), 0);
    const saved = Math.max(Number(balance.saved), 0);
    const whole = available + saved || 1;
    const negative = Number(balance.available) < 0;

    return h('section', { class: 'pocket', 'aria-labelledby': 'pocket-title' },
        h('h2', { id: 'pocket-title', class: 'pocket-title' }, 'Everything you have'),
        h('p', { class: 'pocket-total' }, money(balance.total)),
        h('div', { class: 'pocket-bar', role: 'img', 'aria-label': `${money(balance.available)} available and ${money(balance.saved)} in piggy banks` },
            h('span', { class: 'pocket-available', style: `flex-grow: ${available / whole}` }),
            h('span', { class: 'pocket-saved', style: `flex-grow: ${saved / whole}` })),
        h('dl', { class: 'pocket-legend' },
            h('div', { class: 'legend-available' }, h('dt', {}, 'Available to spend'),
                h('dd', { class: negative ? 'negative' : null }, money(balance.available))),
            h('div', { class: 'legend-saved' }, h('dt', {}, 'Kept in piggy banks'), h('dd', {}, money(balance.saved)))));
}

function monthFigures(summary) {
    const rate = summary.savingsRate === null ? 'No income yet' : `${summary.savingsRate}%`;
    return h('dl', { class: 'figures' },
        h('div', {}, h('dt', {}, 'Came in'), h('dd', { class: 'income' }, money(summary.income))),
        h('div', {}, h('dt', {}, 'Went out'), h('dd', { class: 'expense' }, money(summary.expenses))),
        h('div', {}, h('dt', {}, 'Left over'), h('dd', { class: Number(summary.net) < 0 ? 'expense' : null }, money(summary.net))),
        h('div', {}, h('dt', {}, 'Savings rate'), h('dd', {}, rate)));
}

function alertList(alerts) {
    if (alerts.length === 0) {
        return null;
    }
    return h('section', { class: 'alerts', 'aria-label': 'Alerts' },
        h('ul', {}, alerts.map(alert => h('li', { class: `alert ${alert.level.toLowerCase()}` }, alert.message))));
}

const PRESET_LABELS = {
    FIFTY_THIRTY_TWENTY: '50/30/20',
    SIXTY_THIRTY_TEN: '60/30/10',
    SEVENTY_TWENTY_TEN: '70/20/10',
    CUSTOM: 'Custom',
};

function planDescription(budget) {
    const split = budget.lines.map(line => `${line.percent}%`).join(', ');
    return `${PRESET_LABELS[budget.preset]} plan (${split}) on ${money(budget.plannedIncome)} of income`;
}

function chartPanel(title, description, canvas, wide = false) {
    return h('figure', { class: `chart-panel${wide ? ' wide' : ''}` },
        h('figcaption', {}, h('h3', {}, title), h('p', {}, description)),
        h('div', { class: 'chart-box' }, canvas));
}

function billsPanel(bills, month, refresh) {
    const list = bills.length === 0
        ? emptyState('No fixed expenses yet. Add rent, bills and subscriptions in Fixed expenses.')
        : h('ul', { class: 'bills' }, bills.map(bill => h('li', {},
            h('span', { class: 'bill-name' }, bill.name),
            h('span', { class: 'bill-due' }, `Due ${formatShortDate(bill.dueDate)}`),
            h('span', { class: 'bill-amount' }, money(bill.paidAmount ?? bill.expectedAmount)),
            statusBadge(bill.status),
            bill.status === 'PAID' ? h('span') : h('button', {
                type: 'button', class: 'button small',
                onclick: async () => { if (await openPaymentDialog(bill, month)) { refresh(); } },
            }, 'Mark as paid'))));

    return h('section', { class: 'bills-panel', 'aria-labelledby': 'bills-title' },
        h('h2', { id: 'bills-title' }, `Fixed expenses in ${formatMonth(month)}`), list);
}

export async function render(view, { params, navigate, refresh }) {
    const month = params.get('month') || currentMonth();
    const data = await api.get(query('/api/dashboard', { month }));

    const canvases = {
        rate: h('canvas', { 'aria-label': 'Savings rate per month' }),
        categories: h('canvas', { 'aria-label': 'Spending by category' }),
        plan: h('canvas', { 'aria-label': 'Planned versus actual by budget group' }),
        evolution: h('canvas', { 'aria-label': 'Income and expenses over six months' }),
    };
    const categories = data.summary.expensesByCategory;

    view.replaceChildren(
        pageHead('Dashboard', monthPicker(month, value => navigate('dashboard', { month: value }))),
        h('div', { class: 'overview' }, pocket(data.balance), monthFigures(data.summary)),
        alertList(data.alerts),
        h('section', { class: 'chart-grid', 'aria-label': 'Charts' },
            chartPanel('Savings rate', 'Share of income you kept each month', canvases.rate),
            chartPanel('Where the money went', `Expenses by category in ${formatMonth(month)}`,
                categories.length ? canvases.categories : emptyState('No expenses in this month.')),
            chartPanel('Plan vs actual', planDescription(data.budget), canvases.plan),
            chartPanel('Last six months', 'Income and expenses side by side', canvases.evolution)),
        billsPanel(data.fixedExpenses, month, refresh));

    savingsRateChart(canvases.rate, data.evolution, month);
    if (categories.length) {
        categoryChart(canvases.categories, categories);
    }
    planChart(canvases.plan, data.budget.lines);
    evolutionChart(canvases.evolution, data.evolution);
}

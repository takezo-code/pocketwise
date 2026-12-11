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
        h('h2', { id: 'pocket-title', class: 'pocket-title' }, 'Tudo o que você tem'),
        h('p', { class: 'pocket-total' }, money(balance.total)),
        h('div', { class: 'pocket-bar', role: 'img', 'aria-label': `${money(balance.available)} disponíveis e ${money(balance.saved)} nos cofrinhos` },
            h('span', { class: 'pocket-available', style: `flex-grow: ${available / whole}` }),
            h('span', { class: 'pocket-saved', style: `flex-grow: ${saved / whole}` })),
        h('dl', { class: 'pocket-legend' },
            h('div', { class: 'legend-available' }, h('dt', {}, 'Livre para gastar'),
                h('dd', { class: negative ? 'negative' : null }, money(balance.available))),
            h('div', { class: 'legend-saved' }, h('dt', {}, 'Guardado nos cofrinhos'), h('dd', {}, money(balance.saved)))));
}

function monthFigures(summary) {
    const rate = summary.savingsRate === null ? 'Sem receitas ainda' : `${summary.savingsRate}%`;
    return h('dl', { class: 'figures' },
        h('div', {}, h('dt', {}, 'Entrou'), h('dd', { class: 'income' }, money(summary.income))),
        h('div', {}, h('dt', {}, 'Saiu'), h('dd', { class: 'expense' }, money(summary.expenses))),
        h('div', {}, h('dt', {}, 'Sobrou'), h('dd', { class: Number(summary.net) < 0 ? 'expense' : null }, money(summary.net))),
        h('div', {}, h('dt', {}, 'Taxa de poupança'), h('dd', {}, rate)));
}

function alertList(alerts) {
    if (alerts.length === 0) {
        return null;
    }
    return h('section', { class: 'alerts', 'aria-label': 'Alertas' },
        h('ul', {}, alerts.map(alert => h('li', { class: `alert ${alert.level.toLowerCase()}` }, alert.message))));
}

const PRESET_LABELS = {
    FIFTY_THIRTY_TWENTY: '50/30/20',
    SIXTY_THIRTY_TEN: '60/30/10',
    SEVENTY_TWENTY_TEN: '70/20/10',
    CUSTOM: 'Personalizado',
};

function planDescription(budget) {
    const split = budget.lines.map(line => `${line.percent}%`).join(', ');
    return `Plano ${PRESET_LABELS[budget.preset]} (${split}) sobre ${money(budget.plannedIncome)} de renda`;
}

function chartPanel(title, description, canvas, wide = false) {
    return h('figure', { class: `chart-panel${wide ? ' wide' : ''}` },
        h('figcaption', {}, h('h3', {}, title), h('p', {}, description)),
        h('div', { class: 'chart-box' }, canvas));
}

function billsPanel(bills, month, refresh) {
    const list = bills.length === 0
        ? emptyState('Nenhum gasto fixo ainda. Cadastre aluguel, contas e assinaturas em Gastos fixos.')
        : h('ul', { class: 'bills' }, bills.map(bill => h('li', {},
            h('span', { class: 'bill-name' }, bill.name),
            h('span', { class: 'bill-due' }, `Vence ${formatShortDate(bill.dueDate)}`),
            h('span', { class: 'bill-amount' }, money(bill.paidAmount ?? bill.expectedAmount)),
            statusBadge(bill.status),
            bill.status === 'PAID' ? h('span') : h('button', {
                type: 'button', class: 'button small',
                onclick: async () => { if (await openPaymentDialog(bill, month)) { refresh(); } },
            }, 'Marcar como pago'))));

    return h('section', { class: 'bills-panel', 'aria-labelledby': 'bills-title' },
        h('h2', { id: 'bills-title' }, `Gastos fixos de ${formatMonth(month)}`), list);
}

export async function render(view, { params, navigate, refresh }) {
    const month = params.get('month') || currentMonth();
    const data = await api.get(query('/api/dashboard', { month }));

    const canvases = {
        rate: h('canvas', { 'aria-label': 'Taxa de poupança por mês' }),
        categories: h('canvas', { 'aria-label': 'Gastos por categoria' }),
        plan: h('canvas', { 'aria-label': 'Planejado e realizado por grupo do orçamento' }),
        evolution: h('canvas', { 'aria-label': 'Receitas e despesas nos últimos seis meses' }),
    };
    const categories = data.summary.expensesByCategory;

    view.replaceChildren(
        pageHead('Dashboard', monthPicker(month, value => navigate('dashboard', { month: value }))),
        h('div', { class: 'overview' }, pocket(data.balance), monthFigures(data.summary)),
        alertList(data.alerts),
        h('section', { class: 'chart-grid', 'aria-label': 'Gráficos' },
            chartPanel('Taxa de poupança', 'Quanto da renda você guardou em cada mês', canvases.rate),
            chartPanel('Para onde foi o dinheiro', `Despesas por categoria em ${formatMonth(month)}`,
                categories.length ? canvases.categories : emptyState('Nenhuma despesa neste mês.')),
            chartPanel('Plano e realidade', planDescription(data.budget), canvases.plan),
            chartPanel('Últimos seis meses', 'Receitas e despesas lado a lado', canvases.evolution)),
        billsPanel(data.fixedExpenses, month, refresh));

    savingsRateChart(canvases.rate, data.evolution, month);
    if (categories.length) {
        categoryChart(canvases.categories, categories);
    }
    planChart(canvases.plan, data.budget.lines);
    evolutionChart(canvases.evolution, data.evolution);
}

import { api, query } from '../api.js';
import { currentMonth, emptyState, formatDate, h, money, monthRange, pageHead } from '../ui.js';

function shortcuts() {
    const month = currentMonth();
    const [year, monthNumber] = month.split('-').map(Number);
    const threeMonthsAgo = new Date(Date.UTC(year, monthNumber - 3, 1)).toISOString().slice(0, 7);
    return [
        { label: 'This month', ...monthRange(month) },
        { label: 'Last 3 months', from: `${threeMonthsAgo}-01`, to: monthRange(month).to },
        { label: 'This year', from: `${year}-01-01`, to: `${year}-12-31` },
    ];
}

function periodForm(period, navigate) {
    const form = h('form', {
        class: 'filters',
        onsubmit: event => {
            event.preventDefault();
            navigate('reports', Object.fromEntries(new FormData(form)));
        },
    },
    h('label', {}, 'From', h('input', { type: 'date', name: 'from', value: period.from, required: true })),
    h('label', {}, 'To', h('input', { type: 'date', name: 'to', value: period.to, required: true })),
    h('button', { type: 'submit', class: 'button' }, 'Show report'));

    return h('div', { class: 'period' }, form,
        h('div', { class: 'shortcuts', role: 'group', 'aria-label': 'Quick periods' },
            shortcuts().map(shortcut => h('button', {
                type: 'button',
                class: `chip${shortcut.from === period.from && shortcut.to === period.to ? ' selected' : ''}`,
                'aria-pressed': String(shortcut.from === period.from && shortcut.to === period.to),
                onclick: () => navigate('reports', { from: shortcut.from, to: shortcut.to }),
            }, shortcut.label))));
}

function summaryBlock(summary) {
    return h('dl', { class: 'figures' },
        h('div', {}, h('dt', {}, 'Came in'), h('dd', { class: 'income' }, money(summary.income))),
        h('div', {}, h('dt', {}, 'Went out'), h('dd', { class: 'expense' }, money(summary.expenses))),
        h('div', {}, h('dt', {}, 'Left over'), h('dd', {}, money(summary.net))),
        h('div', {}, h('dt', {}, 'Savings rate'), h('dd', {}, summary.savingsRate === null ? 'No income' : `${summary.savingsRate}%`)),
        h('div', {}, h('dt', {}, 'Put in piggy banks'), h('dd', {}, money(summary.movedToPiggyBanks))));
}

function categoryTable(lines) {
    if (lines.length === 0) {
        return emptyState('No expenses in this period.');
    }
    return h('div', { class: 'table-wrap' }, h('table', { class: 'share-table' },
        h('thead', {}, h('tr', {},
            h('th', { scope: 'col' }, 'Category'), h('th', { scope: 'col' }, 'Group'),
            h('th', { scope: 'col', class: 'number' }, 'Total'), h('th', { scope: 'col' }, 'Share of expenses'))),
        h('tbody', {}, lines.map(line => h('tr', {},
            h('td', {}, line.name),
            h('td', {}, h('span', { class: `group ${line.budgetGroup.toLowerCase()}` }, line.budgetGroup === 'NEEDS' ? 'Need' : 'Want')),
            h('td', { class: 'number' }, money(line.total)),
            h('td', {}, h('div', { class: 'share' },
                h('span', { class: 'share-bar' }, h('span', { style: `width: ${line.percentage}%` })),
                h('span', { class: 'share-value' }, `${line.percentage}%`))))))));
}

export async function render(view, { params, navigate }) {
    const month = monthRange(currentMonth());
    const period = { from: params.get('from') || month.from, to: params.get('to') || month.to };
    const summary = await api.get(query('/api/reports/summary', period));

    view.replaceChildren(
        pageHead('Reports',
            h('a', { class: 'button', href: query('/api/reports/summary.csv', period), download: true }, 'Download CSV'),
            h('a', { class: 'button primary', href: query('/api/reports/summary.pdf', period), download: true }, 'Download PDF')),
        periodForm(period, navigate),
        h('h2', { class: 'section-title' }, `${formatDate(summary.from)} to ${formatDate(summary.to)}`),
        summaryBlock(summary),
        h('h2', { class: 'section-title' }, 'Spending by category'),
        categoryTable(summary.expensesByCategory));
}

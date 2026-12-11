import { api, query } from '../api.js';
import { currentMonth, emptyState, formatDate, h, money, monthRange, pageHead } from '../ui.js';

function shortcuts() {
    const month = currentMonth();
    const [year, monthNumber] = month.split('-').map(Number);
    const threeMonthsAgo = new Date(Date.UTC(year, monthNumber - 3, 1)).toISOString().slice(0, 7);
    return [
        { label: 'Este mês', ...monthRange(month) },
        { label: 'Últimos 3 meses', from: `${threeMonthsAgo}-01`, to: monthRange(month).to },
        { label: 'Este ano', from: `${year}-01-01`, to: `${year}-12-31` },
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
    h('label', {}, 'De', h('input', { type: 'date', name: 'from', value: period.from, required: true })),
    h('label', {}, 'Até', h('input', { type: 'date', name: 'to', value: period.to, required: true })),
    h('button', { type: 'submit', class: 'button' }, 'Ver relatório'));

    return h('div', { class: 'period' }, form,
        h('div', { class: 'shortcuts', role: 'group', 'aria-label': 'Períodos rápidos' },
            shortcuts().map(shortcut => h('button', {
                type: 'button',
                class: `chip${shortcut.from === period.from && shortcut.to === period.to ? ' selected' : ''}`,
                'aria-pressed': String(shortcut.from === period.from && shortcut.to === period.to),
                onclick: () => navigate('reports', { from: shortcut.from, to: shortcut.to }),
            }, shortcut.label))));
}

function summaryBlock(summary) {
    return h('dl', { class: 'figures' },
        h('div', {}, h('dt', {}, 'Entrou'), h('dd', { class: 'income' }, money(summary.income))),
        h('div', {}, h('dt', {}, 'Saiu'), h('dd', { class: 'expense' }, money(summary.expenses))),
        h('div', {}, h('dt', {}, 'Sobrou'), h('dd', {}, money(summary.net))),
        h('div', {}, h('dt', {}, 'Taxa de poupança'), h('dd', {}, summary.savingsRate === null ? 'Sem receitas' : `${summary.savingsRate}%`)),
        h('div', {}, h('dt', {}, 'Guardado nos cofrinhos'), h('dd', {}, money(summary.movedToPiggyBanks))));
}

function categoryTable(lines) {
    if (lines.length === 0) {
        return emptyState('Nenhuma despesa neste período.');
    }
    return h('div', { class: 'table-wrap' }, h('table', { class: 'share-table' },
        h('thead', {}, h('tr', {},
            h('th', { scope: 'col' }, 'Categoria'), h('th', { scope: 'col' }, 'Grupo'),
            h('th', { scope: 'col', class: 'number' }, 'Total'), h('th', { scope: 'col' }, 'Participação nas despesas'))),
        h('tbody', {}, lines.map(line => h('tr', {},
            h('td', {}, line.name),
            h('td', {}, h('span', { class: `group ${line.budgetGroup.toLowerCase()}` }, line.budgetGroup === 'NEEDS' ? 'Necessidade' : 'Desejo')),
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
        pageHead('Relatórios',
            h('a', { class: 'button', href: query('/api/reports/summary.csv', period), download: true }, 'Baixar CSV'),
            h('a', { class: 'button primary', href: query('/api/reports/summary.pdf', period), download: true }, 'Baixar PDF')),
        periodForm(period, navigate),
        h('h2', { class: 'section-title' }, `${formatDate(summary.from)} a ${formatDate(summary.to)}`),
        summaryBlock(summary),
        h('h2', { class: 'section-title' }, 'Gastos por categoria'),
        categoryTable(summary.expensesByCategory));
}

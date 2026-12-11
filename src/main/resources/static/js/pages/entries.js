import { api, query } from '../api.js';
import { categoryOptions } from '../categories.js';
import {
    confirmDialog, currentMonth, emptyState, formatDate, formDialog, h, money, monthRange, pageHead, runAction, today,
} from '../ui.js';

async function openEntryDialog(entry) {
    const options = await categoryOptions();
    return formDialog({
        title: entry ? 'Editar lançamento' : 'Novo lançamento',
        submitLabel: entry ? 'Salvar lançamento' : 'Adicionar lançamento',
        values: entry
            ? { description: entry.description, amount: entry.amount, date: entry.date, categoryId: entry.category.id }
            : { date: today() },
        fields: [
            { name: 'description', label: 'Descrição', required: true },
            { name: 'amount', label: 'Valor (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'date', label: 'Data', type: 'date', required: true },
            { name: 'categoryId', label: 'Categoria', type: 'select', numeric: true, options, placeholder: 'Escolha uma categoria', required: true },
        ],
        onSubmit: values => entry ? api.put(`/api/entries/${entry.id}`, values) : api.post('/api/entries', values),
    });
}

function filters(current, onChange, categories) {
    const form = h('form', { class: 'filters', onchange: () => onChange(Object.fromEntries(new FormData(form))) },
        h('label', {}, 'De', h('input', { type: 'date', name: 'from', value: current.from })),
        h('label', {}, 'Até', h('input', { type: 'date', name: 'to', value: current.to })),
        h('label', {}, 'Tipo', h('select', { name: 'type' },
            [['', 'Todos'], ['INCOME', 'Receita'], ['EXPENSE', 'Despesa']].map(([value, label]) =>
                h('option', { value, selected: current.type === value }, label)))),
        h('label', {}, 'Categoria', h('select', { name: 'categoryId' },
            h('option', { value: '' }, 'Todas'),
            categories.map(group => h('optgroup', { label: group.label },
                group.options.map(option => h('option', {
                    value: option.value, selected: String(option.value) === current.categoryId,
                }, option.label)))))));
    form.addEventListener('submit', event => event.preventDefault());
    return form;
}

function table(entries, refresh) {
    if (entries.length === 0) {
        return emptyState('Nada registrado neste período. Adicione sua primeira receita ou despesa.');
    }
    const income = entries.filter(entry => entry.type === 'INCOME').reduce((sum, entry) => sum + Number(entry.amount), 0);
    const expense = entries.filter(entry => entry.type === 'EXPENSE').reduce((sum, entry) => sum + Number(entry.amount), 0);

    return h('div', { class: 'table-wrap' }, h('table', {},
        h('thead', {}, h('tr', {},
            h('th', { scope: 'col' }, 'Data'), h('th', { scope: 'col' }, 'Descrição'),
            h('th', { scope: 'col' }, 'Categoria'), h('th', { scope: 'col', class: 'number' }, 'Valor'),
            h('th', { scope: 'col' }, h('span', { class: 'visually-hidden' }, 'Ações')))),
        h('tbody', {}, entries.map(entry => h('tr', {},
            h('td', {}, formatDate(entry.date)),
            h('td', { class: 'wrap' }, entry.description, entry.fixedExpenseId ? h('span', { class: 'tag' }, 'Fixo') : null),
            h('td', {}, entry.category.name),
            h('td', { class: `number ${entry.type === 'INCOME' ? 'income' : 'expense'}` },
                `${entry.type === 'INCOME' ? '+' : '−'} ${money(entry.amount)}`),
            h('td', { class: 'row-actions' },
                h('button', { type: 'button', class: 'link', onclick: async () => { if (await openEntryDialog(entry)) { refresh(); } } }, 'Editar'),
                h('button', {
                    type: 'button', class: 'link danger',
                    onclick: async () => {
                        const confirmed = await confirmDialog({
                            title: 'Excluir lançamento?', confirmLabel: 'Excluir lançamento',
                            message: `"${entry.description}" (${money(entry.amount)}) será removido e o saldo vai mudar.`,
                        });
                        if (confirmed && await runAction(() => api.del(`/api/entries/${entry.id}`), 'Lançamento excluído') !== undefined) {
                            refresh();
                        }
                    },
                }, 'Excluir'))))),
        h('tfoot', {}, h('tr', {},
            h('td', { colspan: 3 }, `${entries.length} ${entries.length === 1 ? 'lançamento' : 'lançamentos'}`),
            h('td', { class: 'number', colspan: 2 },
                h('span', { class: 'income' }, `+ ${money(income)}`), ' ', h('span', { class: 'expense' }, `− ${money(expense)}`))))));
}

export async function render(view, { params, navigate, refresh }) {
    const range = monthRange(currentMonth());
    const current = {
        from: params.get('from') || range.from,
        to: params.get('to') || range.to,
        type: params.get('type') || '',
        categoryId: params.get('categoryId') || '',
    };
    const [entries, categories] = await Promise.all([
        api.get(query('/api/entries', current)),
        categoryOptions(),
    ]);

    view.replaceChildren(
        pageHead('Lançamentos', h('button', {
            type: 'button', class: 'button primary',
            onclick: async () => { if (await openEntryDialog()) { refresh(); } },
        }, 'Novo lançamento')),
        filters(current, values => navigate('entries', values), categories),
        table(entries, refresh));
}

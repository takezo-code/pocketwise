import { api, query } from '../api.js';
import { categoryOptions } from '../categories.js';
import {
    confirmDialog, currentMonth, emptyState, formatDate, formDialog, h, money, monthRange, pageHead, runAction, today,
} from '../ui.js';

async function openEntryDialog(entry) {
    const options = await categoryOptions();
    return formDialog({
        title: entry ? 'Edit entry' : 'Add entry',
        submitLabel: entry ? 'Save entry' : 'Add entry',
        values: entry
            ? { description: entry.description, amount: entry.amount, date: entry.date, categoryId: entry.category.id }
            : { date: today() },
        fields: [
            { name: 'description', label: 'Description', required: true },
            { name: 'amount', label: 'Amount (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'date', label: 'Date', type: 'date', required: true },
            { name: 'categoryId', label: 'Category', type: 'select', numeric: true, options, placeholder: 'Choose a category', required: true },
        ],
        onSubmit: values => entry ? api.put(`/api/entries/${entry.id}`, values) : api.post('/api/entries', values),
    });
}

function filters(current, onChange, categories) {
    const form = h('form', { class: 'filters', onchange: () => onChange(Object.fromEntries(new FormData(form))) },
        h('label', {}, 'From', h('input', { type: 'date', name: 'from', value: current.from })),
        h('label', {}, 'To', h('input', { type: 'date', name: 'to', value: current.to })),
        h('label', {}, 'Type', h('select', { name: 'type' },
            [['', 'All'], ['INCOME', 'Income'], ['EXPENSE', 'Expense']].map(([value, label]) =>
                h('option', { value, selected: current.type === value }, label)))),
        h('label', {}, 'Category', h('select', { name: 'categoryId' },
            h('option', { value: '' }, 'All'),
            categories.map(group => h('optgroup', { label: group.label },
                group.options.map(option => h('option', {
                    value: option.value, selected: String(option.value) === current.categoryId,
                }, option.label)))))));
    form.addEventListener('submit', event => event.preventDefault());
    return form;
}

function table(entries, refresh) {
    if (entries.length === 0) {
        return emptyState('Nothing recorded in this period. Add your first income or expense.');
    }
    const income = entries.filter(entry => entry.type === 'INCOME').reduce((sum, entry) => sum + Number(entry.amount), 0);
    const expense = entries.filter(entry => entry.type === 'EXPENSE').reduce((sum, entry) => sum + Number(entry.amount), 0);

    return h('div', { class: 'table-wrap' }, h('table', {},
        h('thead', {}, h('tr', {},
            h('th', { scope: 'col' }, 'Date'), h('th', { scope: 'col' }, 'Description'),
            h('th', { scope: 'col' }, 'Category'), h('th', { scope: 'col', class: 'number' }, 'Amount'),
            h('th', { scope: 'col' }, h('span', { class: 'visually-hidden' }, 'Actions')))),
        h('tbody', {}, entries.map(entry => h('tr', {},
            h('td', {}, formatDate(entry.date)),
            h('td', { class: 'wrap' }, entry.description, entry.fixedExpenseId ? h('span', { class: 'tag' }, 'Fixed') : null),
            h('td', {}, entry.category.name),
            h('td', { class: `number ${entry.type === 'INCOME' ? 'income' : 'expense'}` },
                `${entry.type === 'INCOME' ? '+' : '−'} ${money(entry.amount)}`),
            h('td', { class: 'row-actions' },
                h('button', { type: 'button', class: 'link', onclick: async () => { if (await openEntryDialog(entry)) { refresh(); } } }, 'Edit'),
                h('button', {
                    type: 'button', class: 'link danger',
                    onclick: async () => {
                        const confirmed = await confirmDialog({
                            title: 'Delete entry?', confirmLabel: 'Delete entry',
                            message: `"${entry.description}" (${money(entry.amount)}) will be removed and the balance will change.`,
                        });
                        if (confirmed && await runAction(() => api.del(`/api/entries/${entry.id}`), 'Entry deleted') !== undefined) {
                            refresh();
                        }
                    },
                }, 'Delete'))))),
        h('tfoot', {}, h('tr', {},
            h('td', { colspan: 3 }, `${entries.length} entries`),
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
        pageHead('Entries', h('button', {
            type: 'button', class: 'button primary',
            onclick: async () => { if (await openEntryDialog()) { refresh(); } },
        }, 'Add entry')),
        filters(current, values => navigate('entries', values), categories),
        table(entries, refresh));
}

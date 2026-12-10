import { api, query } from '../api.js';
import { categoryOptions } from '../categories.js';
import {
    confirmDialog, currentMonth, emptyState, formatShortDate, formDialog, h, money, monthPicker, pageHead, runAction, today,
} from '../ui.js';

const STATUS_LABELS = { PAID: 'Paid', PENDING: 'Pending', OVERDUE: 'Overdue' };

export function statusBadge(status) {
    return h('span', { class: `status ${status.toLowerCase()}` }, STATUS_LABELS[status]);
}

export function openPaymentDialog(bill, month) {
    const paidOn = month === currentMonth() ? today() : bill.dueDate;
    return formDialog({
        title: `Pay ${bill.name}`,
        intro: 'Enter what you really paid. It is recorded as an expense entry.',
        submitLabel: 'Mark as paid',
        values: { amount: bill.expectedAmount, paidOn },
        fields: [
            { name: 'amount', label: 'Amount paid (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'paidOn', label: 'Paid on', type: 'date', required: true },
        ],
        onSubmit: values => api.post(`/api/fixed-expenses/${bill.id}/payments`, { month, ...values }),
    });
}

async function openFixedExpenseDialog(expense) {
    const options = await categoryOptions('EXPENSE');
    return formDialog({
        title: expense ? 'Edit fixed expense' : 'Add fixed expense',
        intro: 'Bills that come back every month. You confirm the real amount when you pay.',
        submitLabel: expense ? 'Save fixed expense' : 'Add fixed expense',
        values: expense
            ? { name: expense.name, expectedAmount: expense.expectedAmount, dueDay: expense.dueDay, categoryId: expense.category.id }
            : {},
        fields: [
            { name: 'name', label: 'Name', required: true },
            { name: 'expectedAmount', label: 'Expected amount (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'dueDay', label: 'Due day of the month', type: 'number', min: '1', max: '31', step: '1', required: true, hint: 'Day 31 falls on the last day of shorter months.' },
            { name: 'categoryId', label: 'Category', type: 'select', numeric: true, options, placeholder: 'Choose a category', required: true },
        ],
        onSubmit: values => expense
            ? api.put(`/api/fixed-expenses/${expense.id}`, values)
            : api.post('/api/fixed-expenses', values),
    });
}

function actions(bill, expense, month, refresh) {
    const pay = bill.status === 'PAID'
        ? h('button', {
            type: 'button', class: 'link',
            onclick: async () => {
                const confirmed = await confirmDialog({
                    title: 'Undo payment?', confirmLabel: 'Undo payment',
                    message: `The ${money(bill.paidAmount)} expense entry for ${bill.name} will be deleted.`,
                });
                if (confirmed && await runAction(() => api.del(`/api/entries/${bill.entryId}`), 'Payment undone') !== undefined) {
                    refresh();
                }
            },
        }, 'Undo payment')
        : h('button', {
            type: 'button', class: 'button small',
            onclick: async () => { if (await openPaymentDialog(bill, month)) { refresh(); } },
        }, 'Mark as paid');

    return h('td', { class: 'row-actions' }, pay,
        h('button', { type: 'button', class: 'link', onclick: async () => { if (await openFixedExpenseDialog(expense)) { refresh(); } } }, 'Edit'),
        h('button', {
            type: 'button', class: 'link danger',
            onclick: async () => {
                const confirmed = await confirmDialog({
                    title: `Delete ${bill.name}?`, confirmLabel: 'Delete fixed expense',
                    message: 'It stops showing up every month. Payments already made stay in your entries.',
                });
                if (confirmed && await runAction(() => api.del(`/api/fixed-expenses/${bill.id}`), 'Fixed expense deleted') !== undefined) {
                    refresh();
                }
            },
        }, 'Delete'));
}

export async function render(view, { params, navigate, refresh }) {
    const month = params.get('month') || currentMonth();
    const [bills, expenses] = await Promise.all([
        api.get(query('/api/fixed-expenses/month', { month })),
        api.get('/api/fixed-expenses'),
    ]);
    const byId = new Map(expenses.map(expense => [expense.id, expense]));
    const expected = bills.reduce((sum, bill) => sum + Number(bill.expectedAmount), 0);
    const paid = bills.reduce((sum, bill) => sum + Number(bill.paidAmount ?? 0), 0);

    const content = bills.length === 0
        ? emptyState('No fixed expenses yet. Add rent, utilities, the card bill or any subscription you pay every month.')
        : h('div', { class: 'table-wrap' }, h('table', {},
            h('thead', {}, h('tr', {},
                h('th', { scope: 'col' }, 'Name'), h('th', { scope: 'col' }, 'Category'), h('th', { scope: 'col' }, 'Due'),
                h('th', { scope: 'col', class: 'number' }, 'Expected'), h('th', { scope: 'col', class: 'number' }, 'Paid'),
                h('th', { scope: 'col' }, 'Status'), h('th', { scope: 'col' }, h('span', { class: 'visually-hidden' }, 'Actions')))),
            h('tbody', {}, bills.map(bill => h('tr', {},
                h('td', {}, bill.name),
                h('td', {}, bill.category.name),
                h('td', {}, formatShortDate(bill.dueDate)),
                h('td', { class: 'number' }, money(bill.expectedAmount)),
                h('td', { class: 'number' }, bill.paidAmount === null ? '' : money(bill.paidAmount)),
                h('td', {}, statusBadge(bill.status)),
                actions(bill, byId.get(bill.id), month, refresh)))),
            h('tfoot', {}, h('tr', {},
                h('td', { colspan: 3 }, `${bills.length} fixed expenses`),
                h('td', { class: 'number' }, money(expected)),
                h('td', { class: 'number' }, money(paid)),
                h('td', { colspan: 2 })))));

    view.replaceChildren(
        pageHead('Fixed expenses',
            monthPicker(month, value => navigate('fixed', { month: value })),
            h('button', {
                type: 'button', class: 'button primary',
                onclick: async () => { if (await openFixedExpenseDialog()) { refresh(); } },
            }, 'Add fixed expense')),
        content);
}

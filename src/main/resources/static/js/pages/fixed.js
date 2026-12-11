import { api, query } from '../api.js';
import { categoryOptions } from '../categories.js';
import {
    confirmDialog, currentMonth, emptyState, formatShortDate, formDialog, h, money, monthPicker, pageHead, runAction, today,
} from '../ui.js';

const STATUS_LABELS = { PAID: 'Pago', PENDING: 'Pendente', OVERDUE: 'Atrasado' };

export function statusBadge(status) {
    return h('span', { class: `status ${status.toLowerCase()}` }, STATUS_LABELS[status]);
}

export function openPaymentDialog(bill, month) {
    const paidOn = month === currentMonth() ? today() : bill.dueDate;
    return formDialog({
        title: `Pagar ${bill.name}`,
        intro: 'Informe quanto você pagou de fato. O valor entra como uma despesa nos lançamentos.',
        submitLabel: 'Marcar como pago',
        values: { amount: bill.expectedAmount, paidOn },
        fields: [
            { name: 'amount', label: 'Valor pago (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'paidOn', label: 'Pago em', type: 'date', required: true },
        ],
        onSubmit: values => api.post(`/api/fixed-expenses/${bill.id}/payments`, { month, ...values }),
    });
}

async function openFixedExpenseDialog(expense) {
    const options = await categoryOptions('EXPENSE');
    return formDialog({
        title: expense ? 'Editar gasto fixo' : 'Novo gasto fixo',
        intro: 'Contas que voltam todo mês. Você confirma o valor real na hora de pagar.',
        submitLabel: expense ? 'Salvar gasto fixo' : 'Adicionar gasto fixo',
        values: expense
            ? { name: expense.name, expectedAmount: expense.expectedAmount, dueDay: expense.dueDay, categoryId: expense.category.id }
            : {},
        fields: [
            { name: 'name', label: 'Nome', required: true },
            { name: 'expectedAmount', label: 'Valor previsto (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'dueDay', label: 'Dia do vencimento', type: 'number', min: '1', max: '31', step: '1', required: true, hint: 'O dia 31 vira o último dia nos meses mais curtos.' },
            { name: 'categoryId', label: 'Categoria', type: 'select', numeric: true, options, placeholder: 'Escolha uma categoria', required: true },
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
                    title: 'Desfazer pagamento?', confirmLabel: 'Desfazer pagamento',
                    message: `A despesa de ${money(bill.paidAmount)} referente a ${bill.name} será excluída dos lançamentos.`,
                });
                if (confirmed && await runAction(() => api.del(`/api/entries/${bill.entryId}`), 'Pagamento desfeito') !== undefined) {
                    refresh();
                }
            },
        }, 'Desfazer pagamento')
        : h('button', {
            type: 'button', class: 'button small',
            onclick: async () => { if (await openPaymentDialog(bill, month)) { refresh(); } },
        }, 'Marcar como pago');

    return h('td', { class: 'row-actions' }, pay,
        h('button', { type: 'button', class: 'link', onclick: async () => { if (await openFixedExpenseDialog(expense)) { refresh(); } } }, 'Editar'),
        h('button', {
            type: 'button', class: 'link danger',
            onclick: async () => {
                const confirmed = await confirmDialog({
                    title: `Excluir ${bill.name}?`, confirmLabel: 'Excluir gasto fixo',
                    message: 'Ele deixa de aparecer todo mês. Os pagamentos já feitos continuam nos lançamentos.',
                });
                if (confirmed && await runAction(() => api.del(`/api/fixed-expenses/${bill.id}`), 'Gasto fixo excluído') !== undefined) {
                    refresh();
                }
            },
        }, 'Excluir'));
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
        ? emptyState('Nenhum gasto fixo ainda. Cadastre aluguel, contas da casa, a fatura do cartão ou qualquer assinatura que você paga todo mês.')
        : h('div', { class: 'table-wrap' }, h('table', {},
            h('thead', {}, h('tr', {},
                h('th', { scope: 'col' }, 'Nome'), h('th', { scope: 'col' }, 'Categoria'), h('th', { scope: 'col' }, 'Vencimento'),
                h('th', { scope: 'col', class: 'number' }, 'Previsto'), h('th', { scope: 'col', class: 'number' }, 'Pago'),
                h('th', { scope: 'col' }, 'Situação'), h('th', { scope: 'col' }, h('span', { class: 'visually-hidden' }, 'Ações')))),
            h('tbody', {}, bills.map(bill => h('tr', {},
                h('td', {}, bill.name),
                h('td', {}, bill.category.name),
                h('td', {}, formatShortDate(bill.dueDate)),
                h('td', { class: 'number' }, money(bill.expectedAmount)),
                h('td', { class: 'number' }, bill.paidAmount === null ? '' : money(bill.paidAmount)),
                h('td', {}, statusBadge(bill.status)),
                actions(bill, byId.get(bill.id), month, refresh)))),
            h('tfoot', {}, h('tr', {},
                h('td', { colspan: 3 }, `${bills.length} ${bills.length === 1 ? 'gasto fixo' : 'gastos fixos'}`),
                h('td', { class: 'number' }, money(expected)),
                h('td', { class: 'number' }, money(paid)),
                h('td', { colspan: 2 })))));

    view.replaceChildren(
        pageHead('Gastos fixos',
            monthPicker(month, value => navigate('fixed', { month: value })),
            h('button', {
                type: 'button', class: 'button primary',
                onclick: async () => { if (await openFixedExpenseDialog()) { refresh(); } },
            }, 'Novo gasto fixo')),
        content);
}

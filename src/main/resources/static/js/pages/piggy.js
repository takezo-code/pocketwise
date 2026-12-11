import { api } from '../api.js';
import {
    confirmDialog, emptyState, formatDate, formDialog, h, money, pageHead, runAction, today,
} from '../ui.js';

function openPiggyBankDialog(piggyBank) {
    return formDialog({
        title: piggyBank ? 'Editar cofrinho' : 'Novo cofrinho',
        intro: 'Separe dinheiro para algo específico. Com uma data-alvo, o app diz quanto guardar por mês.',
        submitLabel: piggyBank ? 'Salvar cofrinho' : 'Criar cofrinho',
        values: piggyBank ? { name: piggyBank.name, targetAmount: piggyBank.targetAmount, targetDate: piggyBank.targetDate } : {},
        fields: [
            { name: 'name', label: 'Nome', required: true },
            { name: 'targetAmount', label: 'Meta (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'targetDate', label: 'Data-alvo (opcional)', type: 'date' },
        ],
        onSubmit: values => piggyBank ? api.put(`/api/piggy-banks/${piggyBank.id}`, values) : api.post('/api/piggy-banks', values),
    });
}

function openMovementDialog(piggyBank, type) {
    const deposit = type === 'DEPOSIT';
    return formDialog({
        title: deposit ? `Guardar em ${piggyBank.name}` : `Retirar de ${piggyBank.name}`,
        intro: deposit
            ? 'O valor sai do saldo livre e fica guardado aqui.'
            : `Você tem ${money(piggyBank.progress.saved)} aqui. O valor volta para o saldo livre.`,
        submitLabel: deposit ? 'Guardar' : 'Retirar',
        values: { date: today() },
        fields: [
            { name: 'amount', label: 'Valor (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'date', label: 'Data', type: 'date', required: true },
        ],
        onSubmit: values => api.post(`/api/piggy-banks/${piggyBank.id}/movements`, { type, ...values }),
    });
}

async function openHistory(piggyBank) {
    const movements = await runAction(() => api.get(`/api/piggy-banks/${piggyBank.id}/movements`));
    if (!movements) {
        return;
    }
    const dialog = h('dialog', { class: 'sheet' },
        h('h2', {}, `Histórico de ${piggyBank.name}`),
        movements.length === 0
            ? emptyState('Nenhuma movimentação ainda.')
            : h('ul', { class: 'history' }, movements.map(movement => h('li', {},
                h('span', {}, formatDate(movement.date)),
                h('span', { class: movement.type === 'DEPOSIT' ? 'income' : 'expense' },
                    `${movement.type === 'DEPOSIT' ? 'Guardado' : 'Retirado'} ${money(movement.amount)}`)))),
        h('div', { class: 'dialog-actions' },
            h('button', { type: 'button', class: 'button primary', onclick: () => dialog.close() }, 'Fechar')));
    dialog.addEventListener('close', () => dialog.remove());
    document.body.append(dialog);
    dialog.showModal();
}

function pace(progress, targetDate) {
    if (progress.completed) {
        return 'Meta alcançada. Mandou bem!';
    }
    if (!targetDate) {
        return `Faltam ${money(progress.remaining)}, sem prazo definido.`;
    }
    if (progress.monthsLeft === 0) {
        return `A data-alvo passou e ainda faltam ${money(progress.remaining)}.`;
    }
    const months = progress.monthsLeft === 1 ? 'este mês' : `por ${progress.monthsLeft} meses`;
    return `Guarde ${money(progress.monthlyNeeded)} ${months} para chegar lá até ${formatDate(targetDate)}.`;
}

function piggyBankItem(piggyBank, refresh) {
    const { progress } = piggyBank;
    const after = result => { if (result) { refresh(); } };
    return h('li', { class: 'piggy' },
        h('div', { class: 'piggy-head' },
            h('h2', {}, piggyBank.name),
            h('p', { class: 'piggy-amounts' },
                h('strong', {}, money(progress.saved)), ` de ${money(piggyBank.targetAmount)}`)),
        h('div', {
            class: 'progress', role: 'progressbar', 'aria-valuemin': '0', 'aria-valuemax': '100',
            'aria-valuenow': String(progress.percentage), 'aria-label': `Progresso de ${piggyBank.name}`,
        }, h('span', { style: `width: ${progress.percentage}%` })),
        h('p', { class: 'piggy-pace' }, `${progress.percentage}% guardado. ${pace(progress, piggyBank.targetDate)}`),
        h('div', { class: 'piggy-actions' },
            h('button', { type: 'button', class: 'button primary small', onclick: async () => after(await openMovementDialog(piggyBank, 'DEPOSIT')) }, 'Guardar'),
            h('button', {
                type: 'button', class: 'button small', disabled: Number(progress.saved) <= 0,
                onclick: async () => after(await openMovementDialog(piggyBank, 'WITHDRAWAL')),
            }, 'Retirar'),
            h('button', { type: 'button', class: 'link', onclick: () => openHistory(piggyBank) }, 'Histórico'),
            h('button', { type: 'button', class: 'link', onclick: async () => after(await openPiggyBankDialog(piggyBank)) }, 'Editar'),
            h('button', {
                type: 'button', class: 'link danger',
                onclick: async () => {
                    const confirmed = await confirmDialog({
                        title: `Excluir ${piggyBank.name}?`, confirmLabel: 'Excluir cofrinho',
                        message: 'Só dá para excluir cofrinhos vazios. Se ainda houver dinheiro, retire antes.',
                    });
                    if (confirmed) {
                        after(await runAction(() => api.del(`/api/piggy-banks/${piggyBank.id}`), 'Cofrinho excluído') !== undefined);
                    }
                },
            }, 'Excluir')));
}

export async function render(view, { refresh }) {
    const [piggyBanks, balance] = await Promise.all([api.get('/api/piggy-banks'), api.get('/api/balance')]);

    view.replaceChildren(
        pageHead('Cofrinhos', h('button', {
            type: 'button', class: 'button primary',
            onclick: async () => { if (await openPiggyBankDialog()) { refresh(); } },
        }, 'Novo cofrinho')),
        h('p', { class: 'lead' },
            `Você tem ${money(balance.saved)} guardados nos cofrinhos e ${money(balance.available)} livres para gastar.`),
        piggyBanks.length === 0
            ? emptyState('Nenhum cofrinho ainda. Crie um para uma viagem, uma reserva de emergência ou qualquer objetivo.')
            : h('ul', { class: 'piggy-list' }, piggyBanks.map(piggyBank => piggyBankItem(piggyBank, refresh))));
}

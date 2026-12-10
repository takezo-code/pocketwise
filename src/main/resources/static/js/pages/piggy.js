import { api } from '../api.js';
import {
    confirmDialog, emptyState, formatDate, formDialog, h, money, pageHead, runAction, today,
} from '../ui.js';

function openPiggyBankDialog(piggyBank) {
    return formDialog({
        title: piggyBank ? 'Edit piggy bank' : 'New piggy bank',
        intro: 'Set money aside for something specific. A target date tells you how much to keep each month.',
        submitLabel: piggyBank ? 'Save piggy bank' : 'Create piggy bank',
        values: piggyBank ? { name: piggyBank.name, targetAmount: piggyBank.targetAmount, targetDate: piggyBank.targetDate } : {},
        fields: [
            { name: 'name', label: 'Name', required: true },
            { name: 'targetAmount', label: 'Target (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'targetDate', label: 'Target date (optional)', type: 'date' },
        ],
        onSubmit: values => piggyBank ? api.put(`/api/piggy-banks/${piggyBank.id}`, values) : api.post('/api/piggy-banks', values),
    });
}

function openMovementDialog(piggyBank, type) {
    const deposit = type === 'DEPOSIT';
    return formDialog({
        title: deposit ? `Put money in ${piggyBank.name}` : `Take money out of ${piggyBank.name}`,
        intro: deposit
            ? 'The amount leaves your available balance and stays kept here.'
            : `You have ${money(piggyBank.progress.saved)} here. It goes back to your available balance.`,
        submitLabel: deposit ? 'Put money in' : 'Take money out',
        values: { date: today() },
        fields: [
            { name: 'amount', label: 'Amount (R$)', type: 'number', step: '0.01', min: '0.01', required: true },
            { name: 'date', label: 'Date', type: 'date', required: true },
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
        h('h2', {}, `${piggyBank.name} history`),
        movements.length === 0
            ? emptyState('No money moved yet.')
            : h('ul', { class: 'history' }, movements.map(movement => h('li', {},
                h('span', {}, formatDate(movement.date)),
                h('span', { class: movement.type === 'DEPOSIT' ? 'income' : 'expense' },
                    `${movement.type === 'DEPOSIT' ? 'Put in' : 'Taken out'} ${money(movement.amount)}`)))),
        h('div', { class: 'dialog-actions' },
            h('button', { type: 'button', class: 'button primary', onclick: () => dialog.close() }, 'Close')));
    dialog.addEventListener('close', () => dialog.remove());
    document.body.append(dialog);
    dialog.showModal();
}

function pace(progress, targetDate) {
    if (progress.completed) {
        return 'Goal reached. Nice work.';
    }
    if (!targetDate) {
        return `${money(progress.remaining)} to go, no deadline.`;
    }
    if (progress.monthsLeft === 0) {
        return `The target date passed with ${money(progress.remaining)} to go.`;
    }
    const months = progress.monthsLeft === 1 ? 'this month' : `for ${progress.monthsLeft} months`;
    return `Keep ${money(progress.monthlyNeeded)} ${months} to reach it by ${formatDate(targetDate)}.`;
}

function piggyBankItem(piggyBank, refresh) {
    const { progress } = piggyBank;
    const after = result => { if (result) { refresh(); } };
    return h('li', { class: 'piggy' },
        h('div', { class: 'piggy-head' },
            h('h2', {}, piggyBank.name),
            h('p', { class: 'piggy-amounts' },
                h('strong', {}, money(progress.saved)), ` of ${money(piggyBank.targetAmount)}`)),
        h('div', {
            class: 'progress', role: 'progressbar', 'aria-valuemin': '0', 'aria-valuemax': '100',
            'aria-valuenow': String(progress.percentage), 'aria-label': `${piggyBank.name} progress`,
        }, h('span', { style: `width: ${progress.percentage}%` })),
        h('p', { class: 'piggy-pace' }, `${progress.percentage}% saved. ${pace(progress, piggyBank.targetDate)}`),
        h('div', { class: 'piggy-actions' },
            h('button', { type: 'button', class: 'button primary small', onclick: async () => after(await openMovementDialog(piggyBank, 'DEPOSIT')) }, 'Put money in'),
            h('button', {
                type: 'button', class: 'button small', disabled: Number(progress.saved) <= 0,
                onclick: async () => after(await openMovementDialog(piggyBank, 'WITHDRAWAL')),
            }, 'Take money out'),
            h('button', { type: 'button', class: 'link', onclick: () => openHistory(piggyBank) }, 'History'),
            h('button', { type: 'button', class: 'link', onclick: async () => after(await openPiggyBankDialog(piggyBank)) }, 'Edit'),
            h('button', {
                type: 'button', class: 'link danger',
                onclick: async () => {
                    const confirmed = await confirmDialog({
                        title: `Delete ${piggyBank.name}?`, confirmLabel: 'Delete piggy bank',
                        message: 'Only empty piggy banks can be deleted. Take the money out first if there is any.',
                    });
                    if (confirmed) {
                        after(await runAction(() => api.del(`/api/piggy-banks/${piggyBank.id}`), 'Piggy bank deleted') !== undefined);
                    }
                },
            }, 'Delete')));
}

export async function render(view, { refresh }) {
    const [piggyBanks, balance] = await Promise.all([api.get('/api/piggy-banks'), api.get('/api/balance')]);

    view.replaceChildren(
        pageHead('Piggy banks', h('button', {
            type: 'button', class: 'button primary',
            onclick: async () => { if (await openPiggyBankDialog()) { refresh(); } },
        }, 'New piggy bank')),
        h('p', { class: 'lead' },
            `You keep ${money(balance.saved)} in piggy banks and have ${money(balance.available)} available to spend.`),
        piggyBanks.length === 0
            ? emptyState('No piggy banks yet. Create one for a trip, an emergency reserve or anything you are saving for.')
            : h('ul', { class: 'piggy-list' }, piggyBanks.map(piggyBank => piggyBankItem(piggyBank, refresh))));
}

import { api } from '../api.js';
import { confirmDialog, emptyState, formDialog, h, money, pageHead, runAction, showFieldErrors, toast } from '../ui.js';

const PRESET_HINTS = {
    FIFTY_THIRTY_TWENTY: 'A divisão clássica. Funciona para a maioria das pessoas.',
    SIXTY_THIRTY_TEN: 'Para quando os custos fixos pesam mais.',
    SEVENTY_TWENTY_TEN: 'Para meses apertados. Ainda guarda alguma coisa.',
    CUSTOM: 'Escolha sua própria divisão. A soma precisa dar 100%.',
};

function presetOption(preset, checked) {
    const split = preset.needsPercent === null
        ? 'Seus números'
        : `Necessidades ${preset.needsPercent}%, desejos ${preset.wantsPercent}%, poupança ${preset.savingsPercent}%`;
    return h('label', { class: 'preset' },
        h('input', { type: 'radio', name: 'preset', value: preset.preset, checked, required: true }),
        h('span', { class: 'preset-label' }, preset.label),
        h('span', { class: 'preset-split' }, split),
        h('span', { class: 'preset-hint' }, PRESET_HINTS[preset.preset]));
}

function percentField(name, label, value) {
    return h('div', { class: 'field' },
        h('label', { for: `budget-${name}` }, label),
        h('input', { id: `budget-${name}`, name, type: 'number', min: '0', max: '100', step: '1', value: value ?? '' }),
        h('small', { class: 'field-error', 'data-error-for': name }));
}

function moneyField(name, label, value, hint) {
    return h('div', { class: 'field' },
        h('label', { for: `budget-${name}` }, label),
        h('input', { id: `budget-${name}`, name, type: 'number', step: '0.01', value: value ?? '', required: true, inputmode: 'decimal' }),
        hint ? h('small', { class: 'hint' }, hint) : null,
        h('small', { class: 'field-error', 'data-error-for': name }));
}

export function budgetForm(settings, presets, { submitLabel, onSaved }) {
    const custom = h('fieldset', { class: 'custom-split', hidden: settings.preset !== 'CUSTOM' },
        h('legend', {}, 'Sua divisão'),
        percentField('needsPercent', 'Necessidades %', settings.needsPercent),
        percentField('wantsPercent', 'Desejos %', settings.wantsPercent),
        percentField('savingsPercent', 'Poupança %', settings.savingsPercent));

    const form = h('form', { class: 'budget-form', novalidate: true },
        h('div', { class: 'field-row' },
            moneyField('monthlyIncome', 'Renda mensal (R$)', settings.monthlyIncome, 'Quanto você costuma ganhar por mês.'),
            moneyField('initialBalance', 'Quanto você tem hoje (R$)', settings.initialBalance, 'Seu saldo antes de qualquer lançamento feito aqui.')),
        h('fieldset', { class: 'presets' },
            h('legend', {}, 'Como você quer dividir sua renda?'),
            presets.map(preset => presetOption(preset, preset.preset === settings.preset))),
        custom,
        h('p', { class: 'form-error', role: 'alert' }),
        h('div', { class: 'dialog-actions' }, h('button', { type: 'submit', class: 'button primary' }, submitLabel)));

    form.addEventListener('change', () => { custom.hidden = form.elements.preset.value !== 'CUSTOM'; });
    form.addEventListener('submit', async event => {
        event.preventDefault();
        const number = name => form.elements[name].value === '' ? null : Number(form.elements[name].value);
        const body = {
            monthlyIncome: number('monthlyIncome'),
            initialBalance: number('initialBalance'),
            preset: form.elements.preset.value || null,
            needsPercent: number('needsPercent'),
            wantsPercent: number('wantsPercent'),
            savingsPercent: number('savingsPercent'),
        };
        try {
            const saved = await api.put('/api/budget/settings', body);
            showFieldErrors(form, null);
            onSaved(saved);
        } catch (error) {
            showFieldErrors(form, error);
        }
    });
    return form;
}

export async function openOnboarding(settings) {
    const presets = await api.get('/api/budget/presets');
    return new Promise(resolve => {
        const dialog = h('dialog', { class: 'sheet wide onboarding' },
            h('h2', {}, 'Boas-vindas ao Pocketwise'),
            h('p', { class: 'dialog-intro' },
                'Conte quanto você ganha e como quer dividir. O dashboard compara cada mês com esse plano, e você pode mudar quando quiser em Configurações.'),
            budgetForm(settings, presets, {
                submitLabel: 'Começar com este plano',
                onSaved: () => { toast('Seu plano está pronto'); dialog.close(); },
            }));
        dialog.addEventListener('cancel', event => event.preventDefault());
        dialog.addEventListener('close', () => { dialog.remove(); resolve(); });
        document.body.append(dialog);
        dialog.showModal();
    });
}

function openCategoryDialog() {
    return formDialog({
        title: 'Nova categoria',
        intro: 'Categorias de despesa são necessidades (não dá para cortar) ou desejos (dá para cortar).',
        submitLabel: 'Adicionar categoria',
        values: { type: 'EXPENSE', budgetGroup: 'NEEDS' },
        fields: [
            { name: 'name', label: 'Nome', required: true },
            { name: 'type', label: 'Tipo', type: 'select', options: [{ value: 'EXPENSE', label: 'Despesa' }, { value: 'INCOME', label: 'Receita' }] },
            {
                name: 'budgetGroup', label: 'Grupo do orçamento (só despesas)', type: 'select', placeholder: 'Nenhum (receita)',
                options: [{ value: 'NEEDS', label: 'Necessidades' }, { value: 'WANTS', label: 'Desejos' }],
            },
        ],
        onSubmit: values => api.post('/api/categories', {
            ...values, budgetGroup: values.type === 'INCOME' ? null : values.budgetGroup,
        }),
    });
}

function categoryList(title, categories, refresh) {
    return h('section', { class: 'category-column' },
        h('h3', {}, title),
        categories.length === 0 ? emptyState('Nenhuma ainda.') : h('ul', { class: 'category-list' }, categories.map(category => h('li', {},
            h('span', {}, category.name),
            category.budgetGroup ? h('span', { class: `group ${category.budgetGroup.toLowerCase()}` }, category.budgetGroup === 'NEEDS' ? 'Necessidade' : 'Desejo') : h('span'),
            h('button', {
                type: 'button', class: 'link danger', 'aria-label': `Excluir ${category.name}`,
                onclick: async () => {
                    const confirmed = await confirmDialog({
                        title: `Excluir ${category.name}?`, confirmLabel: 'Excluir categoria',
                        message: 'Categorias já usadas em lançamentos ou gastos fixos não podem ser excluídas.',
                    });
                    if (confirmed && await runAction(() => api.del(`/api/categories/${category.id}`), 'Categoria excluída') !== undefined) {
                        refresh();
                    }
                },
            }, 'Excluir')))));
}

export async function render(view, { refresh }) {
    const [settings, presets, categories] = await Promise.all([
        api.get('/api/budget/settings'), api.get('/api/budget/presets'), api.get('/api/categories'),
    ]);

    view.replaceChildren(
        pageHead('Configurações'),
        h('section', { class: 'settings-block', 'aria-labelledby': 'plan-title' },
            h('h2', { id: 'plan-title', class: 'section-title' }, 'Plano de orçamento'),
            h('p', { class: 'lead' }, `Planejado sobre ${money(settings.monthlyIncome)} de renda mensal.`),
            budgetForm(settings, presets, { submitLabel: 'Salvar plano', onSaved: () => { toast('Plano salvo'); refresh(); } })),
        h('section', { class: 'settings-block', 'aria-labelledby': 'categories-title' },
            h('div', { class: 'section-head' },
                h('h2', { id: 'categories-title', class: 'section-title' }, 'Categorias'),
                h('button', { type: 'button', class: 'button', onclick: async () => { if (await openCategoryDialog()) { refresh(); } } }, 'Nova categoria')),
            h('div', { class: 'category-columns' },
                categoryList('Despesas', categories.filter(category => category.type === 'EXPENSE'), refresh),
                categoryList('Receitas', categories.filter(category => category.type === 'INCOME'), refresh))));
}

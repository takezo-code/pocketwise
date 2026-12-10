import { api } from '../api.js';
import { confirmDialog, emptyState, formDialog, h, money, pageHead, runAction, showFieldErrors, toast } from '../ui.js';

const PRESET_HINTS = {
    FIFTY_THIRTY_TWENTY: 'The classic split. Works for most people.',
    SIXTY_THIRTY_TEN: 'For when fixed costs take a bigger share.',
    SEVENTY_TWENTY_TEN: 'For tight months. Still saves something.',
    CUSTOM: 'Pick your own split. It has to add up to 100%.',
};

function presetOption(preset, checked) {
    const split = preset.needsPercent === null
        ? 'Your numbers'
        : `Needs ${preset.needsPercent}%, wants ${preset.wantsPercent}%, savings ${preset.savingsPercent}%`;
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
        h('legend', {}, 'Your split'),
        percentField('needsPercent', 'Needs %', settings.needsPercent),
        percentField('wantsPercent', 'Wants %', settings.wantsPercent),
        percentField('savingsPercent', 'Savings %', settings.savingsPercent));

    const form = h('form', { class: 'budget-form', novalidate: true },
        h('div', { class: 'field-row' },
            moneyField('monthlyIncome', 'Monthly income (R$)', settings.monthlyIncome, 'What you usually earn in a month.'),
            moneyField('initialBalance', 'Money you have today (R$)', settings.initialBalance, 'Your balance before any entry recorded here.')),
        h('fieldset', { class: 'presets' },
            h('legend', {}, 'How do you want to split your income?'),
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
            h('h2', {}, 'Welcome to Pocketwise'),
            h('p', { class: 'dialog-intro' },
                'Tell us what you earn and how you want to split it. The dashboard compares every month with this plan. You can change it any time in Settings.'),
            budgetForm(settings, presets, {
                submitLabel: 'Start with this plan',
                onSaved: () => { toast('Your plan is set'); dialog.close(); },
            }));
        dialog.addEventListener('cancel', event => event.preventDefault());
        dialog.addEventListener('close', () => { dialog.remove(); resolve(); });
        document.body.append(dialog);
        dialog.showModal();
    });
}

function openCategoryDialog() {
    return formDialog({
        title: 'Add category',
        intro: 'Expense categories belong to needs (must pay) or wants (could skip).',
        submitLabel: 'Add category',
        values: { type: 'EXPENSE', budgetGroup: 'NEEDS' },
        fields: [
            { name: 'name', label: 'Name', required: true },
            { name: 'type', label: 'Type', type: 'select', options: [{ value: 'EXPENSE', label: 'Expense' }, { value: 'INCOME', label: 'Income' }] },
            {
                name: 'budgetGroup', label: 'Budget group (expenses only)', type: 'select', placeholder: 'None (income)',
                options: [{ value: 'NEEDS', label: 'Needs' }, { value: 'WANTS', label: 'Wants' }],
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
        categories.length === 0 ? emptyState('None yet.') : h('ul', { class: 'category-list' }, categories.map(category => h('li', {},
            h('span', {}, category.name),
            category.budgetGroup ? h('span', { class: `group ${category.budgetGroup.toLowerCase()}` }, category.budgetGroup === 'NEEDS' ? 'Need' : 'Want') : h('span'),
            h('button', {
                type: 'button', class: 'link danger', 'aria-label': `Delete ${category.name}`,
                onclick: async () => {
                    const confirmed = await confirmDialog({
                        title: `Delete ${category.name}?`, confirmLabel: 'Delete category',
                        message: 'Categories already used by entries or fixed expenses cannot be deleted.',
                    });
                    if (confirmed && await runAction(() => api.del(`/api/categories/${category.id}`), 'Category deleted') !== undefined) {
                        refresh();
                    }
                },
            }, 'Delete')))));
}

export async function render(view, { refresh }) {
    const [settings, presets, categories] = await Promise.all([
        api.get('/api/budget/settings'), api.get('/api/budget/presets'), api.get('/api/categories'),
    ]);

    view.replaceChildren(
        pageHead('Settings'),
        h('section', { class: 'settings-block', 'aria-labelledby': 'plan-title' },
            h('h2', { id: 'plan-title', class: 'section-title' }, 'Budget plan'),
            h('p', { class: 'lead' }, `Planned on ${money(settings.monthlyIncome)} of monthly income.`),
            budgetForm(settings, presets, { submitLabel: 'Save plan', onSaved: () => { toast('Plan saved'); refresh(); } })),
        h('section', { class: 'settings-block', 'aria-labelledby': 'categories-title' },
            h('div', { class: 'section-head' },
                h('h2', { id: 'categories-title', class: 'section-title' }, 'Categories'),
                h('button', { type: 'button', class: 'button', onclick: async () => { if (await openCategoryDialog()) { refresh(); } } }, 'Add category')),
            h('div', { class: 'category-columns' },
                categoryList('Expenses', categories.filter(category => category.type === 'EXPENSE'), refresh),
                categoryList('Income', categories.filter(category => category.type === 'INCOME'), refresh))));
}

import { ApiError } from './api.js';

const currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
const longDate = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'short', year: 'numeric', timeZone: 'UTC' });
const shortDate = new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: '2-digit', timeZone: 'UTC' });
const monthLabel = new Intl.DateTimeFormat('pt-BR', { month: 'long', year: 'numeric', timeZone: 'UTC' });
const shortMonth = new Intl.DateTimeFormat('pt-BR', { month: 'short', timeZone: 'UTC' });

export const money = value => currency.format(Number(value ?? 0));
export const formatDate = iso => longDate.format(new Date(`${iso}T00:00:00Z`));
export const formatShortDate = iso => shortDate.format(new Date(`${iso}T00:00:00Z`));
const capitalize = text => text.charAt(0).toUpperCase() + text.slice(1);

export const formatMonth = yearMonth => monthLabel.format(new Date(`${yearMonth}-01T00:00:00Z`));
export const formatShortMonth = yearMonth => capitalize(shortMonth.format(new Date(`${yearMonth}-01T00:00:00Z`)).replace('.', ''));

const pad = number => String(number).padStart(2, '0');

export function today() {
    const now = new Date();
    return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
}

export function currentMonth() {
    return today().slice(0, 7);
}

export function monthRange(yearMonth) {
    const [year, month] = yearMonth.split('-').map(Number);
    const lastDay = new Date(Date.UTC(year, month, 0)).getUTCDate();
    return { from: `${yearMonth}-01`, to: `${yearMonth}-${pad(lastDay)}` };
}

export function h(tag, attributes = {}, ...children) {
    const node = document.createElement(tag);
    for (const [key, value] of Object.entries(attributes)) {
        if (value === null || value === undefined || value === false) {
            continue;
        }
        if (key.startsWith('on')) {
            node.addEventListener(key.slice(2).toLowerCase(), value);
        } else if (key === 'class') {
            node.className = value;
        } else if (key === 'style') {
            node.style.cssText = value;
        } else if (value === true) {
            node.setAttribute(key, '');
        } else {
            node.setAttribute(key, value);
        }
    }
    for (const child of children.flat()) {
        if (child === null || child === undefined || child === false) {
            continue;
        }
        node.append(child instanceof Node ? child : String(child));
    }
    return node;
}

export function pageHead(title, ...actions) {
    return h('header', { class: 'page-head' }, h('h1', {}, title), h('div', { class: 'page-actions' }, actions));
}

export function monthPicker(value, onChange) {
    return h('label', { class: 'month-picker' },
        h('span', { class: 'visually-hidden' }, 'Mês'),
        h('input', {
            type: 'month', value, required: true,
            onchange: event => event.target.value && onChange(event.target.value),
        }));
}

let toastTimer;

export function toast(message, kind = 'ok') {
    const box = document.getElementById('toast');
    box.textContent = message;
    box.className = `visible ${kind}`;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { box.className = ''; }, 3200);
}

export function errorMessage(error) {
    if (error instanceof ApiError) {
        return error.message;
    }
    return 'Não foi possível falar com o servidor. Confira se o app está rodando e tente de novo.';
}

function optionNodes(options, selected) {
    return options.map(option => option.options
        ? h('optgroup', { label: option.label }, optionNodes(option.options, selected))
        : h('option', { value: option.value, selected: String(option.value) === String(selected) }, option.label));
}

function fieldNode(field, value) {
    const id = `field-${field.name}`;
    const common = { id, name: field.name, required: field.required };
    let control;
    if (field.type === 'select') {
        control = h('select', common,
            field.placeholder ? h('option', { value: '' }, field.placeholder) : null,
            optionNodes(field.options, value));
    } else {
        control = h('input', {
            ...common,
            type: field.type || 'text',
            value: value ?? '',
            step: field.step, min: field.min, max: field.max,
            inputmode: field.type === 'number' ? 'decimal' : null,
            autocomplete: 'off',
        });
    }
    return h('div', { class: 'field' },
        h('label', { for: id }, field.label),
        control,
        field.hint ? h('small', { class: 'hint' }, field.hint) : null,
        h('small', { class: 'field-error', 'data-error-for': field.name }));
}

function readValues(form, fields) {
    const values = {};
    for (const field of fields) {
        const raw = form.elements[field.name].value.trim();
        if (raw === '') {
            values[field.name] = null;
        } else if (field.type === 'number' || field.numeric) {
            values[field.name] = Number(raw);
        } else {
            values[field.name] = raw;
        }
    }
    return values;
}

export function showFieldErrors(form, error) {
    form.querySelectorAll('[data-error-for]').forEach(node => { node.textContent = ''; });
    const banner = form.querySelector('.form-error');
    const fieldErrors = error?.fieldErrors || {};
    let unmatched = false;
    for (const [name, message] of Object.entries(fieldErrors)) {
        const target = form.querySelector(`[data-error-for="${name}"]`);
        if (target) {
            target.textContent = message;
        } else {
            unmatched = true;
        }
    }
    if (banner) {
        banner.textContent = error && (Object.keys(fieldErrors).length === 0 || unmatched) ? errorMessage(error) : '';
    }
}

export function formDialog({ title, intro, fields, values = {}, submitLabel, onSubmit }) {
    return new Promise(resolve => {
        const form = h('form', { class: 'dialog-form', novalidate: true },
            h('h2', {}, title),
            intro ? h('p', { class: 'dialog-intro' }, intro) : null,
            fields.map(field => fieldNode(field, values[field.name])),
            h('p', { class: 'form-error', role: 'alert' }),
            h('div', { class: 'dialog-actions' },
                h('button', { type: 'button', class: 'button quiet', onclick: () => dialog.close() }, 'Cancelar'),
                h('button', { type: 'submit', class: 'button primary' }, submitLabel)));
        const dialog = h('dialog', { class: 'sheet' }, form);
        let result = null;

        form.addEventListener('submit', async event => {
            event.preventDefault();
            const submit = form.querySelector('[type="submit"]');
            submit.disabled = true;
            try {
                result = await onSubmit(readValues(form, fields));
                dialog.close();
            } catch (error) {
                showFieldErrors(form, error);
            } finally {
                submit.disabled = false;
            }
        });
        dialog.addEventListener('close', () => { dialog.remove(); resolve(result); });
        document.body.append(dialog);
        dialog.showModal();
        form.querySelector('input, select')?.focus();
    });
}

export function confirmDialog({ title, message, confirmLabel, danger = true }) {
    return new Promise(resolve => {
        let confirmed = false;
        const dialog = h('dialog', { class: 'sheet small' },
            h('h2', {}, title),
            h('p', {}, message),
            h('div', { class: 'dialog-actions' },
                h('button', { type: 'button', class: 'button quiet', onclick: () => dialog.close() }, 'Cancelar'),
                h('button', {
                    type: 'button', class: `button ${danger ? 'danger' : 'primary'}`,
                    onclick: () => { confirmed = true; dialog.close(); },
                }, confirmLabel)));
        dialog.addEventListener('close', () => { dialog.remove(); resolve(confirmed); });
        document.body.append(dialog);
        dialog.showModal();
    });
}

export async function runAction(action, successMessage) {
    try {
        const result = await action();
        if (successMessage) {
            toast(successMessage);
        }
        return result;
    } catch (error) {
        toast(errorMessage(error), 'error');
        return undefined;
    }
}

export function emptyState(message) {
    return h('p', { class: 'empty' }, message);
}

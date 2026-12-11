import { api } from './api.js';
import { destroyCharts } from './charts.js';
import { errorMessage, h } from './ui.js';
import * as dashboard from './pages/dashboard.js';
import * as entries from './pages/entries.js';
import * as fixed from './pages/fixed.js';
import * as piggy from './pages/piggy.js';
import * as reports from './pages/reports.js';
import * as settings from './pages/settings.js';

const pages = { dashboard, entries, fixed, piggy, reports, settings };
const view = document.getElementById('view');

function currentRoute() {
    const [name, search = ''] = location.hash.replace(/^#/, '').split('?');
    return { name: pages[name] ? name : 'dashboard', params: new URLSearchParams(search) };
}

export function navigate(name, params = {}) {
    const search = new URLSearchParams(params).toString();
    location.hash = search ? `${name}?${search}` : name;
}

export async function refresh() {
    const { name, params } = currentRoute();
    document.querySelectorAll('[data-page]').forEach(link => {
        if (link.dataset.page === name) {
            link.setAttribute('aria-current', 'page');
        } else {
            link.removeAttribute('aria-current');
        }
    });
    destroyCharts();
    view.setAttribute('aria-busy', 'true');
    try {
        await pages[name].render(view, { params, navigate, refresh });
    } catch (error) {
        view.replaceChildren(h('section', { class: 'load-error' },
            h('h1', {}, 'Não foi possível carregar esta página'),
            h('p', {}, errorMessage(error)),
            h('button', { type: 'button', class: 'button primary', onclick: refresh }, 'Tentar de novo')));
    } finally {
        view.removeAttribute('aria-busy');
    }
}

async function start() {
    window.addEventListener('hashchange', () => {
        refresh();
        view.focus({ preventScroll: true });
    });
    await refresh();
    try {
        const current = await api.get('/api/budget/settings');
        if (!current.onboardingCompleted) {
            await settings.openOnboarding(current);
            await refresh();
        }
    } catch {
        return;
    }
}

start();

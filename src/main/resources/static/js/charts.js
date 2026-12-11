import { formatShortMonth, money } from './ui.js';

export const colors = {
    needs: '#1F6F4A',
    wants: '#3E6A8A',
    savings: '#C9962B',
    income: '#1F6F4A',
    expense: '#B23A2E',
    ink: '#1C2A24',
    muted: '#5F6E66',
    grid: '#D6DED8',
};

const categoryPalette = ['#1F6F4A', '#3E6A8A', '#C9962B', '#8A5A9E', '#B23A2E', '#4F8F7A', '#C26A2E', '#5E6E8C',
    '#8C9A2E', '#7C5C45'];

const compact = new Intl.NumberFormat('pt-BR', { notation: 'compact', maximumFractionDigits: 1 });

let active = [];

function configureDefaults() {
    const { Chart } = window;
    Chart.defaults.font.family = '"Atkinson Hyperlegible", system-ui, sans-serif';
    Chart.defaults.font.size = 13;
    Chart.defaults.color = colors.muted;
    Chart.defaults.borderColor = colors.grid;
    Chart.defaults.animation = window.matchMedia('(prefers-reduced-motion: reduce)').matches ? false : { duration: 450 };
    Chart.defaults.plugins.legend.labels.boxWidth = 12;
    Chart.defaults.plugins.legend.labels.boxHeight = 12;
}

export function destroyCharts() {
    active.forEach(chart => chart.destroy());
    active = [];
}

function draw(canvas, config) {
    if (!window.Chart) {
        canvas.replaceWith(Object.assign(document.createElement('p'), {
            className: 'empty', textContent: 'Os gráficos precisam de internet para carregar o Chart.js.',
        }));
        return;
    }
    if (!draw.ready) {
        configureDefaults();
        draw.ready = true;
    }
    active.push(new window.Chart(canvas, config));
}

const moneyAxis = { ticks: { callback: value => `R$ ${compact.format(value)}` }, grid: { color: colors.grid } };
const moneyTooltip = { callbacks: { label: context => `${context.dataset.label || context.label}: ${money(context.parsed.y ?? context.parsed)}` } };

export function savingsRateChart(canvas, evolution, selectedMonth) {
    draw(canvas, {
        type: 'bar',
        data: {
            labels: evolution.map(item => formatShortMonth(item.month)),
            datasets: [{
                label: 'Taxa de poupança',
                data: evolution.map(item => item.savingsRate ?? 0),
                backgroundColor: evolution.map(item => {
                    if ((item.savingsRate ?? 0) < 0) {
                        return colors.expense;
                    }
                    return item.month === selectedMonth ? colors.savings : '#E5CF97';
                }),
                borderRadius: 4,
            }],
        },
        options: {
            maintainAspectRatio: false,
            plugins: { legend: { display: false }, tooltip: { callbacks: { label: context => `${context.parsed.y}% da renda guardada` } } },
            scales: { y: { ticks: { callback: value => `${value}%` }, grid: { color: colors.grid } }, x: { grid: { display: false } } },
        },
    });
}

export function categoryChart(canvas, categories) {
    draw(canvas, {
        type: 'doughnut',
        data: {
            labels: categories.map(item => item.name),
            datasets: [{
                data: categories.map(item => item.total),
                backgroundColor: categories.map((_, index) => categoryPalette[index % categoryPalette.length]),
                borderColor: '#FFFFFF',
                borderWidth: 2,
            }],
        },
        options: {
            maintainAspectRatio: false,
            cutout: '62%',
            plugins: {
                legend: { position: 'right' },
                tooltip: { callbacks: { label: context => `${context.label}: ${money(context.parsed)}` } },
            },
        },
    });
}

const BUCKET_LABELS = { NEEDS: 'Necessidades', WANTS: 'Desejos', SAVINGS: 'Poupança' };

export function planChart(canvas, lines) {
    const bucketColor = line => colors[line.bucket.toLowerCase()];
    draw(canvas, {
        type: 'bar',
        data: {
            labels: lines.map(line => BUCKET_LABELS[line.bucket]),
            datasets: [
                { label: 'Planejado', data: lines.map(line => line.planned), backgroundColor: lines.map(line => `${bucketColor(line)}40`), borderColor: lines.map(bucketColor), borderWidth: 1.5, borderRadius: 4 },
                { label: 'Realizado', data: lines.map(line => line.actual), backgroundColor: lines.map(bucketColor), borderRadius: 4 },
            ],
        },
        options: {
            maintainAspectRatio: false,
            plugins: { tooltip: moneyTooltip, legend: { position: 'bottom' } },
            scales: { y: moneyAxis, x: { grid: { display: false } } },
        },
    });
}

export function evolutionChart(canvas, evolution) {
    draw(canvas, {
        type: 'line',
        data: {
            labels: evolution.map(item => formatShortMonth(item.month)),
            datasets: [
                { label: 'Receitas', data: evolution.map(item => item.income), borderColor: colors.income, backgroundColor: colors.income, tension: 0, pointRadius: 3 },
                { label: 'Despesas', data: evolution.map(item => item.expenses), borderColor: colors.expense, backgroundColor: colors.expense, tension: 0, pointRadius: 3 },
            ],
        },
        options: {
            maintainAspectRatio: false,
            interaction: { mode: 'index', intersect: false },
            plugins: { tooltip: moneyTooltip, legend: { position: 'bottom' } },
            scales: { y: moneyAxis, x: { grid: { display: false } } },
        },
    });
}

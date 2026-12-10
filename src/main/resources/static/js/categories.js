import { api } from './api.js';

export async function categoryOptions(type) {
    const categories = await api.get(type ? `/api/categories?type=${type}` : '/api/categories');
    const toOption = category => ({ value: category.id, label: category.name });
    if (type) {
        return categories.map(toOption);
    }
    return [
        { label: 'Income', options: categories.filter(category => category.type === 'INCOME').map(toOption) },
        { label: 'Expense', options: categories.filter(category => category.type === 'EXPENSE').map(toOption) },
    ];
}

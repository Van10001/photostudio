import {api, query} from '../api.js';
import {STATUS_LABELS, el, errorBox, field, pager, spinner} from '../dom.js';
import {bookingsTable} from './bookingsTable.js';

const state = {status: '', page: 1};

export async function myBookingsView() {
    const results = el('div');
    const status = el('select', {
            onchange: () => {
                state.status = status.value;
                state.page = 1;
                load();
            },
        },
        el('option', {value: ''}, 'Все статусы'),
        Object.entries(STATUS_LABELS).map(([value, label]) =>
            el('option', {value, selected: state.status === value}, label)));

    async function load() {
        results.replaceChildren(spinner());
        try {
            const page = await api.get('api/bookings/my' + query({
                status: state.status, page: state.page, size: 10, sort: 'start', order: 'desc',
            }));
            results.replaceChildren(
                bookingsTable(page.items),
                page.total > 0 ? pager(page.page, page.size, page.total, (next) => {
                    state.page = next;
                    load();
                }) : null);
        } catch (e) {
            results.replaceChildren(errorBox(e));
        }
    }

    load();
    return el('div', {},
        el('h1', {}, 'Мои брони'),
        el('div', {class: 'card toolbar'}, field('Статус', status)),
        results);
}

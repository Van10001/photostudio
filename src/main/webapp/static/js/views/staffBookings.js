import {api, query} from '../api.js';
import {fetchAllHalls} from '../data.js';
import {STATUS_LABELS, el, errorBox, field, pager, spinner} from '../dom.js';
import {bookingsTable} from './bookingsTable.js';

const PAGE_SIZE = 15;
const DEFAULTS = {status: '', hallId: '', from: '', to: '', q: '', sort: 'start', order: 'desc', page: 1};
// Фильтры хранятся в модуле, чтобы при возврате со страницы брони список остался прежним
const filters = {...DEFAULTS};

export async function staffBookingsView() {
    const halls = await fetchAllHalls();
    const results = el('div');

    const status = el('select', {},
        el('option', {value: ''}, 'Все статусы'),
        Object.entries(STATUS_LABELS).map(([value, label]) => el('option', {value, selected: filters.status === value}, label)));
    const hall = el('select', {},
        el('option', {value: ''}, 'Все залы'),
        halls.map((item) => el('option', {value: item.id, selected: String(filters.hallId) === String(item.id)}, item.name)));
    const from = el('input', {type: 'date', value: filters.from});
    const to = el('input', {type: 'date', value: filters.to});
    const search = el('input', {type: 'search', placeholder: 'Клиент, email или зал', value: filters.q, maxlength: 100});
    const sort = el('select', {},
        [['start', 'По дате брони'], ['created', 'По дате создания'], ['total', 'По сумме']]
            .map(([value, label]) => el('option', {value, selected: filters.sort === value}, label)));
    const order = el('select', {},
        [['desc', 'По убыванию'], ['asc', 'По возрастанию']]
            .map(([value, label]) => el('option', {value, selected: filters.order === value}, label)));

    function readInputs() {
        Object.assign(filters, {
            status: status.value, hallId: hall.value, from: from.value, to: to.value,
            q: search.value.trim(), sort: sort.value, order: order.value, page: 1,
        });
    }

    function writeInputs() {
        status.value = filters.status;
        hall.value = filters.hallId;
        from.value = filters.from;
        to.value = filters.to;
        search.value = filters.q;
        sort.value = filters.sort;
        order.value = filters.order;
    }

    async function load() {
        results.replaceChildren(spinner());
        try {
            const page = await api.get('api/bookings' + query({...filters, size: PAGE_SIZE}));
            results.replaceChildren(
                bookingsTable(page.items, true),
                page.total > 0 ? pager(page.page, page.size, page.total, (next) => {
                    filters.page = next;
                    load();
                }) : null);
        } catch (e) {
            results.replaceChildren(errorBox(e));
        }
    }

    const reset = el('button', {class: 'btn', type: 'button'}, 'Сбросить');
    reset.addEventListener('click', () => {
        Object.assign(filters, DEFAULTS);
        writeInputs();
        load();
    });

    const form = el('form', {
            class: 'card filters',
            onsubmit: (event) => {
                event.preventDefault();
                readInputs();
                load();
            },
        },
        field('Статус', status), field('Зал', hall), field('С даты', from), field('По дату', to),
        field('Поиск', search), field('Сортировка', sort), field('Порядок', order),
        el('button', {class: 'btn btn-primary', type: 'submit'}, 'Найти'), reset);

    load();
    return el('div', {}, el('h1', {}, 'Все брони'), form, results);
}

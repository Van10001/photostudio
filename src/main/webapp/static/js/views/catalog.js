import {api, query} from '../api.js';
import {getLocations} from '../data.js';
import {el, errorBox, field, money, pager, spinner} from '../dom.js';

const PAGE_SIZE = 6;
// Фильтры хранятся в модуле, поэтому при возврате из карточки зала они сохраняются
const filters = {q: '', locationId: '', minCapacity: '', maxPrice: '', sort: 'name', order: 'asc', page: 1};

export async function catalogView() {
    const locations = await getLocations();
    const locationNames = new Map(locations.map((location) => [location.id, location.name]));
    const results = el('div');

    const search = el('input', {type: 'search', placeholder: 'Название или описание', value: filters.q, maxlength: 100});
    const locationSelect = el('select', {},
        el('option', {value: ''}, 'Все локации'),
        locations.map((item) => el('option', {value: item.id, selected: String(filters.locationId) === String(item.id)}, item.name)));
    const capacity = el('input', {type: 'number', min: 1, placeholder: 'Не менее, чел.', value: filters.minCapacity});
    const price = el('input', {type: 'number', min: 0, step: 1, placeholder: 'Не дороже, руб./ч', value: filters.maxPrice});
    const sort = el('select', {},
        [['name', 'По названию'], ['price', 'По цене'], ['capacity', 'По вместимости']]
            .map(([value, label]) => el('option', {value, selected: filters.sort === value}, label)));
    const order = el('select', {},
        [['asc', 'По возрастанию'], ['desc', 'По убыванию']]
            .map(([value, label]) => el('option', {value, selected: filters.order === value}, label)));

    async function load() {
        results.replaceChildren(spinner());
        try {
            const page = await api.get('api/halls' + query({...filters, size: PAGE_SIZE}));
            results.replaceChildren(renderPage(page));
        } catch (e) {
            results.replaceChildren(errorBox(e));
        }
    }

    function renderPage(page) {
        if (page.items.length === 0) {
            return el('p', {class: 'muted'}, 'По вашему запросу залов не найдено.');
        }
        return el('div', {},
            el('div', {class: 'grid'}, page.items.map((hall) => hallCard(hall, locationNames))),
            pager(page.page, page.size, page.total, (next) => {
                filters.page = next;
                load();
            }));
    }

    const form = el('form', {
            class: 'card filters',
            onsubmit: (event) => {
                event.preventDefault();
                Object.assign(filters, {
                    q: search.value.trim(),
                    locationId: locationSelect.value,
                    minCapacity: capacity.value,
                    maxPrice: price.value,
                    sort: sort.value,
                    order: order.value,
                    page: 1,
                });
                load();
            },
        },
        field('Поиск', search),
        field('Локация', locationSelect),
        field('Вместимость', capacity),
        field('Цена', price),
        field('Сортировка', sort),
        field('Порядок', order),
        el('button', {class: 'btn btn-primary', type: 'submit'}, 'Найти'));

    load();
    return el('div', {}, el('h1', {}, 'Залы студии'), form, results);
}

function hallCard(hall, locationNames) {
    return el('article', {class: 'card hall-card'},
        el('h3', {}, hall.name),
        el('p', {class: 'muted'}, locationNames.get(hall.locationId) ?? ''),
        el('p', {}, hall.description ?? ''),
        el('div', {class: 'chips'},
            el('span', {class: 'chip'}, `${hall.areaSqm} м²`),
            el('span', {class: 'chip'}, `до ${hall.capacity} чел.`)),
        el('div', {class: 'price'}, `${money(hall.pricePerHour)} / час`),
        el('a', {class: 'btn btn-primary', href: '#/hall/' + hall.id}, 'Выбрать время'));
}

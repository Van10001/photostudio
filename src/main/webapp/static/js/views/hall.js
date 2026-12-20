import {api, query} from '../api.js';
import {createCalendar} from '../calendar.js';
import {getLocations} from '../data.js';
import {el, errorBox, fmtDate, money, spinner, toast} from '../dom.js';
import {session} from '../session.js';

const QUOTE_DELAY_MS = 300;

function backLink() {
    return el('a', {class: 'back', href: '#/'}, '← К каталогу');
}

export async function hallView([id]) {
    const [hall, locations] = await Promise.all([api.get('api/halls/' + id), getLocations()]);
    const place = locations.find((item) => item.id === hall.locationId);

    const info = el('div', {class: 'card'},
        el('h1', {}, hall.name),
        el('p', {class: 'muted'}, place ? `${place.name}, ${place.address}` : ''),
        el('p', {}, hall.description ?? ''),
        el('div', {class: 'chips'},
            el('span', {class: 'chip'}, `${hall.areaSqm} м²`),
            el('span', {class: 'chip'}, `до ${hall.capacity} чел.`),
            el('span', {class: 'chip'}, `${money(hall.pricePerHour)} / час`)));

    if (!hall.active) {
        return el('div', {}, backLink(), info,
            el('div', {class: 'alert alert-error'}, 'Этот зал временно недоступен для бронирования.'));
    }

    const equipmentSection = el('div', {class: 'equipment'});
    const quoteBox = el('div', {class: 'quote'});
    const actionBox = el('div', {class: 'actions'});
    const panel = el('div', {class: 'card'});

    let selection = null;
    let equipment = [];
    let quantities = new Map();
    let token = 0;
    let quoteTimer = null;

    const calendar = createCalendar(hall.id, onSelect);

    function bookingRequest() {
        return {
            hallId: hall.id,
            start: selection.start,
            end: selection.end,
            items: [...quantities]
                .filter(([, quantity]) => quantity > 0)
                .map(([equipmentId, quantity]) => ({equipmentId, quantity})),
        };
    }

    function renderPanel() {
        panel.replaceChildren(el('h2', {}, '2. Оборудование и стоимость'));
        if (!selection) {
            panel.append(el('p', {class: 'muted'}, 'Сначала выберите дату и время в календаре.'));
            return;
        }
        panel.append(
            el('p', {},
                el('strong', {}, `${fmtDate(selection.date)}, ${selection.start.slice(11, 16)}–${selection.end.slice(11, 16)}`),
                ` (${selection.hours} ч)`),
            equipmentSection, quoteBox, actionBox);
    }

    async function onSelect(next) {
        selection = next;
        quantities = new Map();
        equipment = [];
        clearTimeout(quoteTimer);
        const current = ++token;
        renderPanel();
        if (!next) {
            return;
        }
        equipmentSection.replaceChildren(spinner());
        quoteBox.replaceChildren();
        actionBox.replaceChildren();
        try {
            const list = await api.get('api/equipment/available' + query({
                locationId: hall.locationId, start: next.start, end: next.end,
            }));
            if (current !== token) {
                return;
            }
            equipment = list;
            renderEquipment();
        } catch (e) {
            if (current === token) {
                equipmentSection.replaceChildren(errorBox(e));
            }
            return;
        }
        refreshQuote();
    }

    function renderEquipment() {
        if (equipment.length === 0) {
            equipmentSection.replaceChildren(
                el('p', {class: 'muted'}, 'В этой локации пока нет оборудования для аренды.'));
            return;
        }
        equipmentSection.replaceChildren(
            el('h3', {}, 'Дополнительное оборудование'),
            el('div', {class: 'table-wrap'}, el('table', {class: 'table'},
                el('thead', {}, el('tr', {},
                    ['Оборудование', 'Цена в час', 'Свободно', 'Количество'].map((title) => el('th', {}, title)))),
                el('tbody', {}, equipment.map(equipmentRow)))));
    }

    function equipmentRow(item) {
        const input = el('input', {
            type: 'number', class: 'qty', min: 0, max: item.availableQuantity, value: 0,
            disabled: item.availableQuantity === 0,
            oninput: () => {
                let quantity = Math.floor(Number(input.value));
                if (!Number.isFinite(quantity) || quantity < 0) {
                    quantity = 0;
                }
                if (quantity > item.availableQuantity) {
                    quantity = item.availableQuantity;
                }
                if (String(quantity) !== input.value) {
                    input.value = quantity;
                }
                quantities.set(item.id, quantity);
                scheduleQuote();
            },
        });
        return el('tr', {},
            el('td', {}, item.name),
            el('td', {}, money(item.pricePerHour)),
            el('td', {}, `${item.availableQuantity} из ${item.totalQuantity}`),
            el('td', {}, input));
    }

    function scheduleQuote() {
        clearTimeout(quoteTimer);
        quoteTimer = setTimeout(refreshQuote, QUOTE_DELAY_MS);
    }

    function loginLinks() {
        const remember = () => {
            session.returnTo = location.hash;
        };
        return el('p', {class: 'alert'},
            el('a', {href: '#/login', onclick: remember}, 'Войдите'), ' или ',
            el('a', {href: '#/register', onclick: remember}, 'зарегистрируйтесь'),
            ', чтобы увидеть стоимость и забронировать зал.');
    }

    async function refreshQuote() {
        const current = token;
        const user = session.user;
        actionBox.replaceChildren();
        if (!selection) {
            return;
        }
        if (!user) {
            quoteBox.replaceChildren(loginLinks());
            return;
        }
        if (user.role !== 'CLIENT') {
            quoteBox.replaceChildren(el('p', {class: 'muted'}, 'Бронирование доступно только клиентам.'));
            return;
        }
        quoteBox.replaceChildren(spinner());
        try {
            const quote = await api.post('api/bookings/quote', bookingRequest());
            if (current !== token) {
                return;
            }
            renderQuote(quote);
        } catch (e) {
            if (current === token) {
                quoteBox.replaceChildren(errorBox(e));
            }
        }
    }

    function renderQuote(quote) {
        quoteBox.replaceChildren(el('table', {class: 'table quote-table'}, el('tbody', {},
            quoteRow(`Аренда зала (${quote.hours} ч)`, quote.hallCost),
            quoteRow('Оборудование', quote.equipmentCost),
            quoteRow('Итого', quote.total, 'total'),
            quoteRow(`Предоплата (${quote.prepaymentPercent}%)`, quote.prepayment, 'prepay'))));
        const button = el('button', {class: 'btn btn-primary', type: 'button'}, 'Забронировать и перейти к оплате');
        button.addEventListener('click', () => book(button));
        actionBox.replaceChildren(button);
    }

    function quoteRow(label, value, cls) {
        return el('tr', {class: cls}, el('td', {}, label), el('td', {class: 'num'}, money(value)));
    }

    async function book(button) {
        button.disabled = true;
        try {
            const created = await api.post('api/bookings', bookingRequest());
            toast('Бронь создана. Осталось внести предоплату.', 'success');
            location.hash = '#/booking/' + created.id;
        } catch (e) {
            toast(e.message, 'error');
            button.disabled = false;
            if (e.status === 409) {
                // Пока вы выбирали, время или оборудование заняли: обновляем данные
                calendar.reload();
            }
        }
    }

    renderPanel();
    return el('div', {class: 'hall-page'},
        backLink(),
        info,
        el('div', {class: 'card'}, el('h2', {}, '1. Дата и время'), calendar.element),
        panel);
}

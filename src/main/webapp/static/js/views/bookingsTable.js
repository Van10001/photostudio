import {el, fmtInterval, money, statusBadge} from '../dom.js';

/** Таблица броней (по данным BookingSummaryDto). showClient добавляет колонку клиента для персонала. */
export function bookingsTable(items, showClient = false) {
    if (items.length === 0) {
        return el('p', {class: 'muted'}, 'Броней не найдено.');
    }
    const titles = ['№', showClient ? 'Клиент' : null, 'Зал', 'Время', 'Статус', 'Сумма', 'Предоплата', '']
        .filter((title) => title !== null);
    return el('div', {class: 'table-wrap'}, el('table', {class: 'table'},
        el('thead', {}, el('tr', {}, titles.map((title) => el('th', {}, title)))),
        el('tbody', {}, items.map((booking) => el('tr', {},
            el('td', {}, String(booking.id)),
            showClient
                ? el('td', {}, booking.clientName, el('br'), el('small', {class: 'muted'}, booking.clientEmail))
                : null,
            el('td', {}, booking.hallName),
            el('td', {}, fmtInterval(booking.start, booking.end)),
            el('td', {}, statusBadge(booking.status)),
            el('td', {class: 'num'}, money(booking.totalPrice)),
            el('td', {class: 'num'}, money(booking.prepaymentAmount)),
            el('td', {}, el('a', {href: '#/booking/' + booking.id}, 'Открыть')))))));
}

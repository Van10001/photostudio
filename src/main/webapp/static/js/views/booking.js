import {api, download} from '../api.js';
import {el, fmtDateTime, fmtInterval, money, statusBadge, toast} from '../dom.js';
import {session} from '../session.js';

const STAFF_ROLES = ['MANAGER', 'ADMIN'];

export async function bookingView([id]) {
    let booking = await api.get('api/bookings/' + id);
    const root = el('div', {class: 'booking-page'});

    async function act(action, button, message, confirmText) {
        if (confirmText && !confirm(confirmText)) {
            return;
        }
        button.disabled = true;
        try {
            booking = await api.post(`api/bookings/${booking.id}/${action}`);
            toast(message, 'success');
            render();
        } catch (e) {
            toast(e.message, 'error');
            button.disabled = false;
        }
    }

    function actionButton(label, cls, action, message, confirmText) {
        const button = el('button', {class: 'btn ' + cls, type: 'button'}, label);
        button.addEventListener('click', () => act(action, button, message, confirmText));
        return button;
    }

    function actions() {
        const user = session.user;
        const started = new Date(booking.start) <= new Date();
        const buttons = [];
        if (user.role === 'CLIENT' && booking.status === 'PENDING_PAYMENT' && !started) {
            buttons.push(actionButton(`Оплатить предоплату ${money(booking.prepaymentAmount)}`,
                'btn-primary', 'pay', 'Предоплата внесена, бронь подтверждена'));
        }
        const cancellable = booking.status === 'PENDING_PAYMENT' || (booking.status === 'CONFIRMED' && !started);
        if (cancellable) {
            buttons.push(actionButton('Отменить бронь', 'btn-danger', 'cancel',
                'Бронь отменена', 'Отменить бронь? Это действие нельзя отменить.'));
        }
        if (STAFF_ROLES.includes(user.role) && booking.status === 'CONFIRMED' && started) {
            buttons.push(actionButton('Отметить завершённой', 'btn-primary', 'complete', 'Бронь завершена'));
        }
        const receipt = el('button', {class: 'btn', type: 'button'}, 'Скачать чек (CSV)');
        receipt.addEventListener('click', async () => {
            try {
                await download(`api/bookings/${booking.id}/receipt`);
            } catch (e) {
                toast(e.message, 'error');
            }
        });
        buttons.push(receipt);
        return el('div', {class: 'actions'}, buttons);
    }

    function render() {
        const user = session.user;
        const backHref = user.role === 'CLIENT' ? '#/my' : '#/staff/bookings';
        root.replaceChildren(
            el('a', {class: 'back', href: backHref}, '← К списку броней'),
            el('div', {class: 'card'},
                el('h1', {}, `Бронь № ${booking.id} `, statusBadge(booking.status)),
                el('dl', {class: 'details'},
                    el('dt', {}, 'Зал'), el('dd', {}, el('a', {href: '#/hall/' + booking.hallId}, booking.hallName)),
                    el('dt', {}, 'Время'), el('dd', {}, fmtInterval(booking.start, booking.end)),
                    STAFF_ROLES.includes(user.role)
                        ? [el('dt', {}, 'Клиент (id)'), el('dd', {}, String(booking.userId))]
                        : null,
                    el('dt', {}, 'Создана'), el('dd', {}, fmtDateTime(booking.createdAt)),
                    el('dt', {}, 'Стоимость'), el('dd', {}, money(booking.totalPrice)),
                    el('dt', {}, 'Предоплата'), el('dd', {}, money(booking.prepaymentAmount))),
                actions()),
            itemsCard(),
            paymentsCard());
    }

    function itemsCard() {
        return el('div', {class: 'card'}, el('h2', {}, 'Оборудование'),
            booking.items.length === 0
                ? el('p', {class: 'muted'}, 'Без дополнительного оборудования.')
                : el('div', {class: 'table-wrap'}, el('table', {class: 'table'},
                    el('thead', {}, el('tr', {}, ['Название', 'Цена в час', 'Количество'].map((t) => el('th', {}, t)))),
                    el('tbody', {}, booking.items.map((item) => el('tr', {},
                        el('td', {}, item.name),
                        el('td', {class: 'num'}, money(item.pricePerHour)),
                        el('td', {class: 'num'}, String(item.quantity))))))));
    }

    function paymentsCard() {
        return el('div', {class: 'card'}, el('h2', {}, 'Платежи'),
            booking.payments.length === 0
                ? el('p', {class: 'muted'}, 'Платежей пока нет.')
                : el('ul', {}, booking.payments.map((payment) =>
                    el('li', {}, `${fmtDateTime(payment.paidAt)}: ${money(payment.amount)}`))));
    }

    render();
    return root;
}

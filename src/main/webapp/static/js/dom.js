// Вспомогательные функции для построения интерфейса.
// Весь динамический текст добавляется как текстовые узлы (не через innerHTML),
// поэтому данные пользователей не могут внедрить HTML или скрипты (защита от XSS).

export function el(tag, attrs = {}, ...children) {
    const node = document.createElement(tag);
    for (const [key, value] of Object.entries(attrs)) {
        if (value === null || value === undefined || value === false) {
            continue;
        }
        if (key === 'class') {
            node.className = value;
        } else if (key.startsWith('on') && typeof value === 'function') {
            node.addEventListener(key.slice(2).toLowerCase(), value);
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
        node.append(child instanceof Node ? child : document.createTextNode(String(child)));
    }
    return node;
}

export const STATUS_LABELS = {
    PENDING_PAYMENT: 'Ожидает оплаты',
    CONFIRMED: 'Подтверждена',
    COMPLETED: 'Завершена',
    CANCELLED: 'Отменена',
};

export const ROLE_LABELS = {
    CLIENT: 'Клиент',
    MANAGER: 'Менеджер',
    ADMIN: 'Администратор',
};

export function pad(number) {
    return String(number).padStart(2, '0');
}

export function money(value) {
    return new Intl.NumberFormat('ru-RU', {style: 'currency', currency: 'RUB'}).format(Number(value));
}

/** "2027-01-12" или "2027-01-12T10:00" → "12.01.2027" */
export function fmtDate(iso) {
    const [year, month, day] = iso.slice(0, 10).split('-');
    return `${day}.${month}.${year}`;
}

export function fmtDateTime(iso) {
    return `${fmtDate(iso)} ${iso.slice(11, 16)}`;
}

export function fmtInterval(start, end) {
    return `${fmtDate(start)} ${start.slice(11, 16)}–${end.slice(11, 16)}`;
}

export function statusBadge(status) {
    return el('span', {class: 'badge badge-' + status.toLowerCase()}, STATUS_LABELS[status] ?? status);
}

export function toast(message, kind = 'info') {
    const box = document.getElementById('toasts');
    const node = el('div', {class: 'toast toast-' + kind}, message);
    box.append(node);
    setTimeout(() => node.remove(), 4500);
}

export function errorBox(error) {
    return el('div', {class: 'alert alert-error'}, error?.message ?? String(error));
}

export function spinner() {
    return el('p', {class: 'muted'}, 'Загрузка…');
}

export function field(label, input, hint) {
    return el('label', {class: 'field'},
        el('span', {class: 'field-label'}, label),
        input,
        hint ? el('small', {class: 'muted'}, hint) : null);
}

export function pager(page, size, total, onPage) {
    const pages = Math.max(1, Math.ceil(total / size));
    return el('div', {class: 'pager'},
        el('button', {class: 'btn btn-small', type: 'button', disabled: page <= 1, onclick: () => onPage(page - 1)}, '← Назад'),
        el('span', {class: 'muted'}, `Страница ${page} из ${pages}, всего ${total}`),
        el('button', {class: 'btn btn-small', type: 'button', disabled: page >= pages, onclick: () => onPage(page + 1)}, 'Вперёд →'));
}

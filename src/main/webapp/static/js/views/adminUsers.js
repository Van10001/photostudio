import {api} from '../api.js';
import {ROLE_LABELS, el, fmtPhone, toast} from '../dom.js';
import {session} from '../session.js';

export async function adminUsersView() {
    const users = await api.get('api/users');
    const me = session.user;

    function roleSelect(user) {
        let current = user.role;
        const select = el('select', {disabled: user.id === me.id},
            Object.entries(ROLE_LABELS).map(([value, label]) => el('option', {value, selected: value === current}, label)));
        select.addEventListener('change', async () => {
            const next = select.value;
            if (!confirm(`Изменить роль пользователя ${user.email} на «${ROLE_LABELS[next]}»?`)) {
                select.value = current;
                return;
            }
            select.disabled = true;
            try {
                await api.put('api/users/' + user.id, {role: next});
                current = next;
                toast('Роль изменена. Пользователю нужно войти заново, чтобы права обновились.', 'success');
            } catch (e) {
                select.value = current;
                toast(e.message, 'error');
            } finally {
                select.disabled = false;
            }
        });
        return select;
    }

    return el('div', {},
        el('h1', {}, 'Пользователи'),
        el('div', {class: 'card'}, el('div', {class: 'table-wrap'}, el('table', {class: 'table'},
            el('thead', {}, el('tr', {}, ['№', 'Email', 'Имя', 'Телефон', 'Роль'].map((title) => el('th', {}, title)))),
            el('tbody', {}, users.map((user) => el('tr', {},
                el('td', {}, String(user.id)),
                el('td', {}, user.email),
                el('td', {}, user.fullName),
                el('td', {}, fmtPhone(user.phone)),
                el('td', {}, roleSelect(user), user.id === me.id ? el('small', {class: 'muted'}, ' это вы') : null))))))));
}

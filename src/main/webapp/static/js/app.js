// Точка входа: восстановление сессии, маршрутизация по hash, меню.
import {setUnauthorizedHandler} from './api.js';
import {ROLE_LABELS, el, errorBox, spinner, toast} from './dom.js';
import {routes} from './routes.js';
import {session} from './session.js';

const viewRoot = document.getElementById('view');
const navRoot = document.getElementById('nav');
const userBox = document.getElementById('user-box');
let renderToken = 0;

function currentPath() {
    const hash = location.hash.replace(/^#/, '');
    return hash === '' ? '/' : hash;
}

function canAccess(route, user) {
    if (!route.roles) {
        return true;
    }
    if (!user) {
        return false;
    }
    return route.roles === 'any' || route.roles.includes(user.role);
}

function renderNav() {
    const path = currentPath();
    navRoot.replaceChildren(...routes
        .filter((route) => route.nav && canAccess(route, session.user))
        .map((route) => {
            const active = (route.nav.active ?? route.pattern).test(path);
            return el('a', {class: 'nav-link' + (active ? ' active' : ''), href: route.nav.href}, route.nav.label);
        }));
}

function renderUserBox() {
    const user = session.user;
    if (!user) {
        userBox.replaceChildren(
            el('a', {class: 'btn btn-small', href: '#/login'}, 'Войти'),
            el('a', {class: 'btn btn-small btn-primary', href: '#/register'}, 'Регистрация'));
        return;
    }
    const logout = el('button', {class: 'btn btn-small', type: 'button'}, 'Выйти');
    logout.addEventListener('click', async () => {
        try {
            await session.logout();
        } catch (e) {
            toast(e.message, 'error');
            return;
        }
        location.hash = '#/';
        render();
    });
    userBox.replaceChildren(
        el('span', {class: 'user-name'}, `${user.fullName} · ${ROLE_LABELS[user.role] ?? user.role}`),
        logout);
}

async function render() {
    const token = ++renderToken;
    const path = currentPath();
    renderNav();

    const route = routes.find((item) => item.pattern.test(path));
    if (!route) {
        viewRoot.replaceChildren(el('div', {class: 'alert alert-error'}, 'Страница не найдена.'),
            el('a', {href: '#/'}, 'На главную'));
        return;
    }
    if (!canAccess(route, session.user)) {
        if (!session.user) {
            session.returnTo = location.hash;
            location.hash = '#/login';
            return;
        }
        viewRoot.replaceChildren(el('div', {class: 'alert alert-error'}, 'Недостаточно прав для просмотра этой страницы.'));
        return;
    }

    viewRoot.replaceChildren(spinner());
    try {
        const node = await route.view(path.match(route.pattern).slice(1));
        if (token === renderToken) {
            viewRoot.replaceChildren(node);
        }
    } catch (e) {
        if (token === renderToken) {
            viewRoot.replaceChildren(errorBox(e));
        }
    }
}

async function start() {
    setUnauthorizedHandler(() => {
        session.clear();
        toast('Сессия истекла, войдите снова', 'error');
        location.hash = '#/login';
    });
    try {
        await session.restore();
    } catch (e) {
        toast(e.message, 'error');
    }
    session.onChange(() => {
        renderNav();
        renderUserBox();
    });
    renderUserBox();
    window.addEventListener('hashchange', render);
    await render();
}

start();

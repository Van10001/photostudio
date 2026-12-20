// Таблица маршрутов: адрес (после #), страница, кто имеет доступ и пункт меню.
// roles: не задано = открыто всем, 'any' = любой вошедший, массив = только указанные роли.
//
// Страницы подгружаются по требованию (import() внутри lazy). Благодаря этому отсутствие или
// ошибка в одном файле ломает только свою страницу, а не всё приложение, и пользователь видит,
// что именно не загрузилось.

const STAFF = ['MANAGER', 'ADMIN'];

function lazy(load, exportName) {
    return async (params) => {
        let module;
        try {
            module = await load();
        } catch (e) {
            console.error(e);
            throw new Error('Не удалось загрузить часть приложения. Обновите страницу (Ctrl+F5). '
                + 'Если ошибка повторяется, проверьте, что все файлы из static/js скопированы на сервер. '
                + 'Подробности: ' + e.message);
        }
        if (typeof module[exportName] !== 'function') {
            throw new Error(`В загруженном модуле нет страницы «${exportName}». Скорее всего, файл устарел: замените его новой версией.`);
        }
        return module[exportName](params);
    };
}

export const routes = [
    {
        pattern: /^\/$/, view: lazy(() => import('./views/catalog.js'), 'catalogView'),
        nav: {label: 'Каталог', href: '#/', active: /^\/(hall\/\d+)?$/},
    },
    {pattern: /^\/hall\/(\d+)$/, view: lazy(() => import('./views/hall.js'), 'hallView')},
    {pattern: /^\/booking\/(\d+)$/, view: lazy(() => import('./views/booking.js'), 'bookingView'), roles: 'any'},
    {
        pattern: /^\/my$/, view: lazy(() => import('./views/my.js'), 'myBookingsView'), roles: ['CLIENT'],
        nav: {label: 'Мои брони', href: '#/my'},
    },
    {
        pattern: /^\/staff\/bookings$/, view: lazy(() => import('./views/staffBookings.js'), 'staffBookingsView'),
        roles: STAFF, nav: {label: 'Брони', href: '#/staff/bookings'},
    },
    {
        pattern: /^\/staff\/reports$/, view: lazy(() => import('./views/reports.js'), 'reportsView'),
        roles: STAFF, nav: {label: 'Отчёты', href: '#/staff/reports'},
    },
    {
        pattern: /^\/admin\/catalog$/, view: lazy(() => import('./views/adminCatalog.js'), 'adminCatalogView'),
        roles: ['ADMIN'], nav: {label: 'Управление каталогом', href: '#/admin/catalog'},
    },
    {
        pattern: /^\/admin\/users$/, view: lazy(() => import('./views/adminUsers.js'), 'adminUsersView'),
        roles: ['ADMIN'], nav: {label: 'Пользователи', href: '#/admin/users'},
    },
    {pattern: /^\/login$/, view: lazy(() => import('./views/auth.js'), 'loginView')},
    {pattern: /^\/register$/, view: lazy(() => import('./views/auth.js'), 'registerView')},
];
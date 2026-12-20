// Таблица маршрутов: адрес (после #), страница, кто имеет доступ и пункт меню.
// roles: не задано = открыто всем, 'any' = любой вошедший, массив = только указанные роли.
import {loginView, registerView} from './views/auth.js';
import {bookingView} from './views/booking.js';
import {catalogView} from './views/catalog.js';
import {hallView} from './views/hall.js';
import {myBookingsView} from './views/my.js';

export const routes = [
    {
        pattern: /^\/$/, view: catalogView,
        nav: {label: 'Каталог', href: '#/', active: /^\/(hall\/\d+)?$/},
    },
    {pattern: /^\/hall\/(\d+)$/, view: hallView},
    {pattern: /^\/booking\/(\d+)$/, view: bookingView, roles: 'any'},
    {
        pattern: /^\/my$/, view: myBookingsView, roles: ['CLIENT'],
        nav: {label: 'Мои брони', href: '#/my'},
    },
    {pattern: /^\/login$/, view: loginView},
    {pattern: /^\/register$/, view: registerView},
];

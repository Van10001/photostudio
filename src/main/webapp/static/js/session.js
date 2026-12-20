// Текущий пользователь. Данные хранятся на сервере в HttpSession, здесь только копия для интерфейса.
import {api} from './api.js';

let current = null;
const listeners = [];

function notify() {
    listeners.forEach((listener) => listener(current));
}

export const session = {
    /** Адрес, на который вернуть пользователя после входа. */
    returnTo: null,

    get user() {
        return current;
    },

    onChange(listener) {
        listeners.push(listener);
    },

    async restore() {
        try {
            current = await api.get('api/auth/me');
        } catch (e) {
            if (e.status !== 401) {
                throw e;
            }
            current = null;
        }
        notify();
    },

    async login(email, password) {
        current = await api.post('api/auth/login', {email, password});
        notify();
    },

    async register(data) {
        current = await api.post('api/auth/register', data);
        notify();
    },

    async logout() {
        await api.post('api/auth/logout');
        current = null;
        notify();
    },

    /** Сброс без запроса к серверу: сессия уже недействительна. */
    clear() {
        current = null;
        notify();
    },
};

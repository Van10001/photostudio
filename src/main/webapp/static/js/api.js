// Единая обёртка над fetch: JSON, обработка ошибок сервера, параметры запроса.

export class ApiError extends Error {
    constructor(status, code, message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}

let unauthorizedHandler = null;

/** Вызывается, когда сервер отвечает 401 на обычный запрос (сессия истекла). */
export function setUnauthorizedHandler(handler) {
    unauthorizedHandler = handler;
}

async function request(method, url, body) {
    const options = {method, headers: {}, credentials: 'same-origin'};
    if (body !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }
    let response;
    try {
        response = await fetch(url, options);
    } catch (e) {
        throw new ApiError(0, 'NETWORK', 'Нет связи с сервером. Проверьте, что приложение запущено.');
    }
    if (response.status === 204) {
        return null;
    }
    const isJson = (response.headers.get('Content-Type') || '').includes('application/json');
    const data = isJson ? await response.json() : null;
    if (!response.ok) {
        if (response.status === 401 && unauthorizedHandler && !url.startsWith('api/auth/')) {
            unauthorizedHandler();
        }
        throw new ApiError(response.status, data?.error ?? 'ERROR',
            data?.message ?? 'Ошибка сервера (' + response.status + ')');
    }
    return data;
}

export const api = {
    get: (url) => request('GET', url),
    post: (url, body) => request('POST', url, body),
    put: (url, body) => request('PUT', url, body),
    delete: (url) => request('DELETE', url),
};

/** Собирает строку параметров, пропуская пустые значения. */
export function query(params) {
    const search = new URLSearchParams();
    for (const [key, value] of Object.entries(params)) {
        if (value !== null && value !== undefined && value !== '') {
            search.set(key, value);
        }
    }
    const text = search.toString();
    return text ? '?' + text : '';
}

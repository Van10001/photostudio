// Календарь бронирования: месячная сетка, выбор дня и диапазона часов.
// Данные о занятости берутся с сервера: GET api/halls/{id}/availability.
import {api, query} from './api.js';
import {el, errorBox, fmtDate, pad} from './dom.js';

const MONTHS = ['Январь', 'Февраль', 'Март', 'Апрель', 'Май', 'Июнь', 'Июль', 'Август',
    'Сентябрь', 'Октябрь', 'Ноябрь', 'Декабрь'];
const WEEKDAYS = ['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Вс'];

const isoDate = (year, month, day) => `${year}-${pad(month + 1)}-${pad(day)}`;

function todayIso() {
    const now = new Date();
    return isoDate(now.getFullYear(), now.getMonth(), now.getDate());
}

/**
 * @param hallId   идентификатор зала
 * @param onChange вызывается с null или {date, from, to, hours, start, end} при изменении выбора
 * @returns {{element: HTMLElement, reload: function}}
 */
export function createCalendar(hallId, onChange) {
    const now = new Date();
    const startYear = now.getFullYear();
    const startMonth = now.getMonth();
    let year = startYear;
    let month = startMonth;
    let data = null;
    let error = null;
    let selectedDate = null;
    let selection = null;
    let loadToken = 0;
    const element = el('div', {class: 'calendar'});

    function parseAvailability(dto) {
        const busy = new Map();
        for (const slot of dto.busy) {
            const date = slot.start.slice(0, 10);
            const from = Number(slot.start.slice(11, 13));
            const to = Number(slot.end.slice(11, 13));
            if (!busy.has(date)) {
                busy.set(date, new Set());
            }
            for (let hour = from; hour < to; hour++) {
                busy.get(date).add(hour);
            }
        }
        return {
            workStart: Number(dto.workStart.slice(0, 2)),
            workEnd: Number(dto.workEnd.slice(0, 2)),
            busy,
        };
    }

    function isHourFree(date, hour) {
        if (data.busy.get(date)?.has(hour)) {
            return false;
        }
        const today = new Date();
        const todayDate = todayIso();
        if (date < todayDate) {
            return false;
        }
        // Час, который уже начался, забронировать нельзя
        return !(date === todayDate && hour <= today.getHours());
    }

    function freeHours(date) {
        let count = 0;
        for (let hour = data.workStart; hour < data.workEnd; hour++) {
            if (isHourFree(date, hour)) {
                count++;
            }
        }
        return count;
    }

    async function load() {
        const token = ++loadToken;
        element.replaceChildren(el('p', {class: 'muted'}, 'Загрузка календаря…'));
        try {
            const lastDay = new Date(year, month + 1, 0).getDate();
            const dto = await api.get(`api/halls/${hallId}/availability`
                + query({from: isoDate(year, month, 1), to: isoDate(year, month, lastDay)}));
            if (token !== loadToken) {
                return;
            }
            data = parseAvailability(dto);
            error = null;
        } catch (e) {
            if (token !== loadToken) {
                return;
            }
            data = null;
            error = e;
        }
        render();
    }

    function setSelection(next) {
        selection = next;
        if (!next) {
            onChange(null);
            return;
        }
        onChange({
            date: selectedDate,
            from: next.from,
            to: next.to,
            hours: next.to - next.from,
            start: `${selectedDate}T${pad(next.from)}:00`,
            end: `${selectedDate}T${pad(next.to)}:00`,
        });
    }

    function shiftMonth(delta) {
        month += delta;
        if (month < 0) {
            month = 11;
            year--;
        } else if (month > 11) {
            month = 0;
            year++;
        }
        selectedDate = null;
        setSelection(null);
        load();
    }

    function selectDate(date) {
        selectedDate = date;
        setSelection(null);
        render();
    }

    /**
     * Первый клик выбирает час. Клик по соседнему свободному часу удлиняет бронь,
     * клик по крайнему выбранному часу укорачивает её, любой другой клик начинает выбор заново.
     */
    function toggleHour(hour) {
        let next;
        if (!selection) {
            next = {from: hour, to: hour + 1};
        } else if (hour >= selection.from && hour < selection.to) {
            if (selection.to - selection.from === 1) {
                next = null;
            } else if (hour === selection.from) {
                next = {from: hour + 1, to: selection.to};
            } else if (hour === selection.to - 1) {
                next = {from: selection.from, to: hour};
            } else {
                next = {from: hour, to: hour + 1};
            }
        } else if (hour === selection.to) {
            next = {from: selection.from, to: hour + 1};
        } else if (hour === selection.from - 1) {
            next = {from: hour, to: selection.to};
        } else {
            next = {from: hour, to: hour + 1};
        }
        setSelection(next);
        render();
    }

    function header() {
        const atStart = year === startYear && month === startMonth;
        return el('div', {class: 'cal-header'},
            el('button', {class: 'btn btn-small', type: 'button', disabled: atStart, onclick: () => shiftMonth(-1)}, '←'),
            el('strong', {}, `${MONTHS[month]} ${year}`),
            el('button', {class: 'btn btn-small', type: 'button', onclick: () => shiftMonth(1)}, '→'));
    }

    function grid() {
        const offset = (new Date(year, month, 1).getDay() + 6) % 7;
        const daysInMonth = new Date(year, month + 1, 0).getDate();
        const total = data.workEnd - data.workStart;
        const today = todayIso();
        const cells = [];
        for (let i = 0; i < offset; i++) {
            cells.push(el('div', {class: 'day day-empty'}));
        }
        for (let day = 1; day <= daysInMonth; day++) {
            const date = isoDate(year, month, day);
            const free = freeHours(date);
            let status;
            if (date < today) {
                status = 'past';
            } else if (free === 0) {
                status = 'full';
            } else {
                status = free === total ? 'free' : 'partial';
            }
            cells.push(el('button', {
                type: 'button',
                class: `day day-${status}` + (date === selectedDate ? ' selected' : ''),
                disabled: free === 0,
                title: free === 0 ? 'Нет свободных часов' : `Свободно часов: ${free}`,
                onclick: () => selectDate(date),
            }, String(day)));
        }
        return el('div', {class: 'cal-grid'},
            WEEKDAYS.map((name) => el('div', {class: 'weekday'}, name)),
            cells);
    }

    function dayPanel() {
        if (!selectedDate) {
            return el('p', {class: 'muted'}, 'Выберите день в календаре. Зелёные дни свободны, жёлтые заняты частично.');
        }
        const buttons = [];
        for (let hour = data.workStart; hour < data.workEnd; hour++) {
            const free = isHourFree(selectedDate, hour);
            const chosen = selection && hour >= selection.from && hour < selection.to;
            buttons.push(el('button', {
                type: 'button',
                class: 'hour' + (chosen ? ' chosen' : '') + (free ? '' : ' busy'),
                disabled: !free,
                title: `${pad(hour)}:00–${pad(hour + 1)}:00`,
                onclick: () => toggleHour(hour),
            }, `${pad(hour)}:00`));
        }
        return el('div', {class: 'day-panel'},
            el('h3', {}, fmtDate(selectedDate)),
            el('p', {class: 'muted'}, 'Нажмите на свободный час. Соседние часы удлиняют бронь, повторный клик по крайнему часу убирает его.'),
            el('div', {class: 'hours'}, buttons),
            selection
                ? el('p', {class: 'selected-summary'},
                    `Выбрано: ${pad(selection.from)}:00–${pad(selection.to)}:00 (${selection.to - selection.from} ч)`)
                : null);
    }

    function render() {
        if (error) {
            element.replaceChildren(errorBox(error),
                el('button', {class: 'btn', type: 'button', onclick: load}, 'Повторить'));
            return;
        }
        element.replaceChildren(header(), grid(), dayPanel());
    }

    load();

    return {
        element,
        /** Перечитать занятость (например, после конфликта при создании брони). */
        reload() {
            setSelection(null);
            return load();
        },
    };
}

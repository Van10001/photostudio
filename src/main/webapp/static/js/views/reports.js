import {api, download, query} from '../api.js';
import {amount, el, errorBox, field, spinner, toast} from '../dom.js';

const REPORTS = [
    {id: 'revenue', label: 'Выручка по залам и месяцам', fields: ['year']},
    {id: 'utilization', label: 'Загрузка залов', fields: ['from', 'to']},
    {id: 'top-equipment', label: 'Популярное оборудование', fields: ['from', 'to', 'limit']},
    {id: 'top-clients', label: 'Активные клиенты', fields: ['from', 'to', 'minBookings', 'limit']},
];

const FIELDS = {
    year: {label: 'Год', type: 'number', min: 2000, max: 2100, initial: () => new Date().getFullYear()},
    from: {label: 'С даты', type: 'date'},
    to: {label: 'По дату', type: 'date'},
    limit: {label: 'Сколько строк', type: 'number', min: 1, max: 100, initial: () => 10},
    minBookings: {label: 'Минимум броней', type: 'number', min: 1, max: 1000, initial: () => 1},
};

const MONEY_SUFFIX = ', руб.';
let selectedId = REPORTS[0].id;

export async function reportsView() {
    const root = el('div');

    function show(id) {
        selectedId = id;
        root.replaceChildren(el('h1', {}, 'Отчёты'), tabs(), reportPanel(REPORTS.find((report) => report.id === id)));
    }

    function tabs() {
        return el('div', {class: 'tabs'}, REPORTS.map((report) =>
            el('button', {
                class: 'tab' + (report.id === selectedId ? ' active' : ''),
                type: 'button',
                onclick: () => show(report.id),
            }, report.label)));
    }

    show(selectedId);
    return root;
}

function reportPanel(report) {
    const inputs = {};
    const controls = report.fields.map((name) => {
        const def = FIELDS[name];
        const input = el('input', {
            type: def.type, min: def.min, max: def.max, value: def.initial ? def.initial() : null,
        });
        inputs[name] = input;
        return field(def.label, input);
    });
    const result = el('div');

    const params = () => Object.fromEntries(report.fields.map((name) => [name, inputs[name].value]));

    async function run() {
        result.replaceChildren(spinner());
        try {
            const table = await api.get(`api/reports/${report.id}` + query(params()));
            result.replaceChildren(renderTable(table));
        } catch (e) {
            result.replaceChildren(errorBox(e));
        }
    }

    const csv = el('button', {class: 'btn', type: 'button'}, 'Скачать CSV');
    csv.addEventListener('click', async () => {
        try {
            await download(`api/reports/${report.id}` + query({...params(), format: 'csv'}));
        } catch (e) {
            toast(e.message, 'error');
        }
    });

    const form = el('form', {
            class: 'card filters',
            onsubmit: (event) => {
                event.preventDefault();
                run();
            },
        },
        controls,
        el('button', {class: 'btn btn-primary', type: 'submit'}, 'Показать'),
        csv);

    run();
    return el('div', {}, form, result);
}

function formatCell(column, value) {
    if (typeof value !== 'number') {
        return String(value ?? '');
    }
    if (column.endsWith(MONEY_SUFFIX)) {
        // Единица измерения уже указана в заголовке колонки
        return amount(value);
    }
    if (column === 'Загрузка, %') {
        return value.toFixed(1) + ' %';
    }
    return new Intl.NumberFormat('ru-RU').format(value);
}

function renderRow(table, row) {
    const cells = row.map((value, index) => el('td',
        {class: typeof value === 'number' ? 'num' : null},
        formatCell(table.columns[index], value)));
    return el('tr', {class: row[0] === 'Итого' ? 'total-row' : null}, cells);
}

function renderTable(table) {
    const header = [
        el('h2', {}, table.title),
        ...table.preamble.map((row) => el('p', {class: 'muted'}, `${row[0]}: ${row.slice(1).join(' ')}`)),
    ];
    if (table.rows.length === 0) {
        return el('div', {class: 'card'}, header, el('p', {}, 'Нет данных за выбранный период.'));
    }
    const head = el('thead', {}, el('tr', {}, table.columns.map((title) => el('th', {}, title))));
    const body = el('tbody', {}, table.rows.map((row) => renderRow(table, row)));
    return el('div', {class: 'card'}, header, el('div', {class: 'table-wrap'}, el('table', {class: 'table'}, head, body)));
}

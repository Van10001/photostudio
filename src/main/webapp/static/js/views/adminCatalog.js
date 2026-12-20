import {api, query} from '../api.js';
import {fetchAllHalls, getLocations, resetLocations} from '../data.js';
import {el, errorBox, field, fmtPhone, money, spinner, toast} from '../dom.js';

const TABS = ['Локации', 'Залы', 'Оборудование'];
let selectedTab = 0;

export async function adminCatalogView() {
    const root = el('div');

    async function show(index) {
        selectedTab = index;
        const content = el('div', {}, spinner());
        root.replaceChildren(el('h1', {}, 'Управление каталогом'), tabs(), content);
        try {
            const locations = await getLocations();
            const sections = [locationsSection(), hallsSection(locations), equipmentSection(locations)];
            content.replaceChildren(crudSection(sections[index]));
        } catch (e) {
            content.replaceChildren(errorBox(e));
        }
    }

    function tabs() {
        return el('div', {class: 'tabs'}, TABS.map((title, index) =>
            el('button', {
                class: 'tab' + (index === selectedTab ? ' active' : ''),
                type: 'button',
                onclick: () => show(index),
            }, title)));
    }

    await show(selectedTab);
    return root;
}

function yesNo(value) {
    return value ? 'Да' : 'Нет';
}

function locationsSection() {
    return {
        title: 'локацию',
        itemName: (row) => row.name,
        fetchRows: async () => {
            resetLocations();
            return getLocations();
        },
        columns: [
            {title: 'Название', render: (row) => row.name},
            {title: 'Адрес', render: (row) => row.address},
            {title: 'Телефон', render: (row) => fmtPhone(row.phone)},
        ],
        fields: [
            {key: 'name', label: 'Название', type: 'text', required: true, max: 100},
            {key: 'address', label: 'Адрес', type: 'text', required: true, max: 255},
            {key: 'phone', label: 'Телефон (+375 29 123-45-67)', type: 'text', max: 20},
        ],
        defaults: {},
        save: (id, payload) => (id ? api.put('api/locations/' + id, payload) : api.post('api/locations', payload)),
        remove: (id) => api.delete('api/locations/' + id),
        deleteHint: 'Локацию нельзя удалить, пока в ней есть залы или оборудование.',
    };
}

function hallsSection(locations) {
    const names = new Map(locations.map((item) => [item.id, item.name]));
    return {
        title: 'зал',
        itemName: (row) => row.name,
        fetchRows: fetchAllHalls,
        columns: [
            {title: 'Название', render: (row) => row.name},
            {title: 'Локация', render: (row) => names.get(row.locationId) ?? ''},
            {title: 'Площадь, м²', render: (row) => row.areaSqm, num: true},
            {title: 'Вместимость', render: (row) => row.capacity, num: true},
            {title: 'Цена в час', render: (row) => money(row.pricePerHour), num: true},
            {title: 'Активен', render: (row) => yesNo(row.active)},
        ],
        fields: [
            {key: 'locationId', label: 'Локация', type: 'select', numeric: true, required: true,
                options: locations.map((item) => ({value: item.id, label: item.name}))},
            {key: 'name', label: 'Название', type: 'text', required: true, max: 100},
            {key: 'description', label: 'Описание', type: 'textarea', max: 500},
            {key: 'areaSqm', label: 'Площадь, м²', type: 'number', required: true, min: 1, max: 10000, step: 1},
            {key: 'capacity', label: 'Вместимость, чел.', type: 'number', required: true, min: 1, max: 1000, step: 1},
            {key: 'pricePerHour', label: 'Цена за час, руб.', type: 'number', required: true, min: 0.01, step: 0.01},
            {key: 'active', label: 'Доступен для бронирования', type: 'checkbox'},
        ],
        defaults: {active: true, locationId: locations[0]?.id},
        save: (id, payload) => (id ? api.put('api/halls/' + id, payload) : api.post('api/halls', payload)),
        remove: (id) => api.delete('api/halls/' + id),
        deleteHint: 'Зал с бронями удалить нельзя: снимите галочку «Доступен для бронирования».',
    };
}

function equipmentSection(locations) {
    const names = new Map(locations.map((item) => [item.id, item.name]));
    return {
        title: 'оборудование',
        itemName: (row) => row.name,
        fetchRows: () => api.get('api/equipment' + query({activeOnly: false})),
        columns: [
            {title: 'Название', render: (row) => row.name},
            {title: 'Локация', render: (row) => names.get(row.locationId) ?? ''},
            {title: 'Цена в час', render: (row) => money(row.pricePerHour), num: true},
            {title: 'Количество', render: (row) => row.totalQuantity, num: true},
            {title: 'Активно', render: (row) => yesNo(row.active)},
        ],
        fields: [
            {key: 'locationId', label: 'Локация', type: 'select', numeric: true, required: true,
                options: locations.map((item) => ({value: item.id, label: item.name}))},
            {key: 'name', label: 'Название', type: 'text', required: true, max: 100},
            {key: 'pricePerHour', label: 'Цена за час, руб.', type: 'number', required: true, min: 0, step: 0.01},
            {key: 'totalQuantity', label: 'Количество', type: 'number', required: true, min: 1, max: 1000, step: 1},
            {key: 'active', label: 'Доступно для аренды', type: 'checkbox'},
        ],
        defaults: {active: true, locationId: locations[0]?.id},
        save: (id, payload) => (id ? api.put('api/equipment/' + id, payload) : api.post('api/equipment', payload)),
        remove: (id) => api.delete('api/equipment/' + id),
        deleteHint: 'Оборудование, которое уже бралось в аренду, удалить нельзя: снимите галочку «Доступно для аренды».',
    };
}

/** Универсальный список с добавлением, редактированием и удалением по описанию раздела. */
function crudSection(config) {
    const listBox = el('div');
    const formBox = el('div');
    let rows = [];

    async function reload() {
        listBox.replaceChildren(spinner());
        try {
            rows = await config.fetchRows();
            listBox.replaceChildren(renderList());
        } catch (e) {
            listBox.replaceChildren(errorBox(e));
        }
    }

    function renderList() {
        if (rows.length === 0) {
            return el('p', {class: 'muted'}, 'Записей пока нет.');
        }
        return el('div', {class: 'table-wrap'}, el('table', {class: 'table'},
            el('thead', {}, el('tr', {}, [...config.columns.map((column) => column.title), ''].map((title) => el('th', {}, title)))),
            el('tbody', {}, rows.map((row) => el('tr', {},
                config.columns.map((column) => el('td', {class: column.num ? 'num' : null}, column.render(row))),
                el('td', {class: 'row-actions'}, rowButtons(row)))))));
    }

    function rowButtons(row) {
        const edit = el('button', {class: 'btn btn-small', type: 'button'}, 'Изменить');
        edit.addEventListener('click', () => openForm(row));
        const remove = el('button', {class: 'btn btn-small btn-danger', type: 'button'}, 'Удалить');
        remove.addEventListener('click', () => removeRow(row, remove));
        return [edit, remove];
    }

    async function removeRow(row, button) {
        if (!confirm(`Удалить «${config.itemName(row)}»?`)) {
            return;
        }
        button.disabled = true;
        try {
            await config.remove(row.id);
            toast('Запись удалена', 'success');
            await reload();
        } catch (e) {
            toast(`${e.message} ${e.status === 409 ? config.deleteHint : ''}`.trim(), 'error');
            button.disabled = false;
        }
    }

    function createInput(def, value) {
        switch (def.type) {
            case 'textarea':
                return el('textarea', {rows: 3, maxlength: def.max}, value ?? '');
            case 'select':
                return el('select', {required: def.required}, def.options.map((option) =>
                    el('option', {value: option.value, selected: String(option.value) === String(value)}, option.label)));
            case 'checkbox':
                return el('input', {type: 'checkbox', checked: Boolean(value)});
            case 'number':
                return el('input', {type: 'number', required: def.required, min: def.min, max: def.max, step: def.step, value});
            default:
                return el('input', {type: 'text', required: def.required, maxlength: def.max, value});
        }
    }

    function readInput(def, input) {
        switch (def.type) {
            case 'checkbox':
                return input.checked;
            case 'number':
                return input.value === '' ? null : Number(input.value);
            case 'select':
                return def.numeric ? Number(input.value) : input.value;
            default:
                return input.value.trim();
        }
    }

    function openForm(row) {
        const isNew = !row;
        const values = row ?? config.defaults;
        const inputs = config.fields.map((def) => ({def, input: createInput(def, values[def.key])}));
        const error = el('div', {class: 'alert alert-error', hidden: true});
        const submit = el('button', {class: 'btn btn-primary', type: 'submit'}, isNew ? 'Создать' : 'Сохранить');
        const cancel = el('button', {class: 'btn', type: 'button'}, 'Отмена');
        cancel.addEventListener('click', () => formBox.replaceChildren());

        const form = el('form', {
                class: 'card form',
                onsubmit: async (event) => {
                    event.preventDefault();
                    error.hidden = true;
                    submit.disabled = true;
                    const payload = {};
                    inputs.forEach(({def, input}) => {
                        payload[def.key] = readInput(def, input);
                    });
                    try {
                        await config.save(isNew ? null : row.id, payload);
                        toast(isNew ? 'Запись создана' : 'Изменения сохранены', 'success');
                        formBox.replaceChildren();
                        await reload();
                    } catch (e) {
                        error.textContent = e.message;
                        error.hidden = false;
                        submit.disabled = false;
                    }
                },
            },
            el('h3', {}, isNew ? `Новая запись: ${config.title}` : `Изменение: ${config.itemName(row)}`),
            inputs.map(({def, input}) => (def.type === 'checkbox'
                ? el('label', {class: 'check'}, input, ' ', def.label)
                : field(def.label, input))),
            error,
            el('div', {class: 'actions'}, submit, cancel));
        formBox.replaceChildren(form);
        form.scrollIntoView?.({behavior: 'smooth', block: 'center'});
    }

    const add = el('button', {class: 'btn btn-primary', type: 'button'}, `Добавить ${config.title}`);
    add.addEventListener('click', () => openForm(null));

    reload();
    return el('div', {}, el('div', {class: 'toolbar-line'}, add), formBox, el('div', {class: 'card'}, listBox));
}

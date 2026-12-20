// Справочники, которые меняются редко и используются на нескольких страницах.
import {api, query} from './api.js';

let locations = null;

export async function getLocations() {
    if (!locations) {
        locations = await api.get('api/locations');
    }
    return locations;
}

export function resetLocations() {
    locations = null;
}

/** Все залы, включая отключённые: нужны в фильтрах и админке. */
export async function fetchAllHalls() {
    const page = await api.get('api/halls' + query({activeOnly: false, size: 100, sort: 'name'}));
    return page.items;
}

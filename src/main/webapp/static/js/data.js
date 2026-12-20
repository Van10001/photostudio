// Справочники, которые меняются редко и используются на нескольких страницах.
import {api} from './api.js';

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

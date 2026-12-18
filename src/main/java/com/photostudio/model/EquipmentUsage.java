package com.photostudio.model;

/** Оборудование и сколько единиц уже занято на запрошенный интервал. */
public record EquipmentUsage(Equipment equipment, int reserved) {
}
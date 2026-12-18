package com.photostudio.dao;

import com.photostudio.model.Equipment;
import com.photostudio.model.EquipmentUsage;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EquipmentDao {
    Equipment create(Equipment equipment);

    Optional<Equipment> findById(long id);

    List<Equipment> findAll(Long locationId, boolean activeOnly);

    /** Активное оборудование локации с числом занятых единиц на интервал. */
    List<EquipmentUsage> findWithUsage(long locationId, LocalDateTime start, LocalDateTime end);

    int countReserved(long equipmentId, LocalDateTime start, LocalDateTime end);

    boolean update(Equipment equipment);

    boolean delete(long id);
}
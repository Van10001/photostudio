package com.photostudio.service;

import com.photostudio.dto.AvailableEquipmentDto;
import com.photostudio.dto.EquipmentDto;

import java.time.LocalDateTime;
import java.util.List;

public interface EquipmentService {
    List<EquipmentDto> getAll(Long locationId, boolean activeOnly);

    EquipmentDto get(long id);

    EquipmentDto create(EquipmentDto dto);

    EquipmentDto update(long id, EquipmentDto dto);

    void delete(long id);

    List<AvailableEquipmentDto> getAvailable(Long locationId, LocalDateTime start, LocalDateTime end);
}
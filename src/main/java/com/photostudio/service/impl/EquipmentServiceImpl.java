package com.photostudio.service.impl;

import com.photostudio.dao.EquipmentDao;
import com.photostudio.dao.LocationDao;
import com.photostudio.dto.AvailableEquipmentDto;
import com.photostudio.dto.EquipmentDto;
import com.photostudio.exception.EntityNotFoundException;
import com.photostudio.exception.ValidationException;
import com.photostudio.model.Equipment;
import com.photostudio.service.EquipmentService;
import com.photostudio.util.Validator;

import java.time.LocalDateTime;
import java.util.List;

public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentDao equipmentDao;
    private final LocationDao locationDao;

    public EquipmentServiceImpl(EquipmentDao equipmentDao, LocationDao locationDao) {
        this.equipmentDao = equipmentDao;
        this.locationDao = locationDao;
    }

    @Override
    public List<EquipmentDto> getAll(Long locationId, boolean activeOnly) {
        return equipmentDao.findAll(locationId, activeOnly).stream().map(EquipmentServiceImpl::toDto).toList();
    }

    @Override
    public EquipmentDto get(long id) {
        return equipmentDao.findById(id)
                .map(EquipmentServiceImpl::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Оборудование", id));
    }

    @Override
    public EquipmentDto create(EquipmentDto dto) {
        return toDto(equipmentDao.create(toEntity(null, dto)));
    }

    @Override
    public EquipmentDto update(long id, EquipmentDto dto) {
        Equipment equipment = toEntity(id, dto);
        if (!equipmentDao.update(equipment)) {
            throw new EntityNotFoundException("Оборудование", id);
        }
        return toDto(equipment);
    }

    @Override
    public void delete(long id) {
        if (!equipmentDao.delete(id)) {
            throw new EntityNotFoundException("Оборудование", id);
        }
    }

    @Override
    public List<AvailableEquipmentDto> getAvailable(Long locationId, LocalDateTime start, LocalDateTime end) {
        long id = Validator.requireId(locationId, "Локация");
        if (start == null || end == null || !end.isAfter(start)) {
            throw new ValidationException("Укажите корректный интервал: start должен быть раньше end");
        }
        if (locationDao.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Локация", id);
        }
        return equipmentDao.findWithUsage(id, start, end).stream()
                .map(usage -> new AvailableEquipmentDto(usage.equipment().id(), usage.equipment().name(),
                        usage.equipment().pricePerHour(), usage.equipment().totalQuantity(),
                        Math.max(0, usage.equipment().totalQuantity() - usage.reserved())))
                .toList();
    }

    private Equipment toEntity(Long id, EquipmentDto dto) {
        long locationId = Validator.requireId(dto.locationId(), "Локация");
        if (locationDao.findById(locationId).isEmpty()) {
            throw new ValidationException("Указанная локация не найдена");
        }
        return new Equipment(id, locationId,
                Validator.requireText(dto.name(), "Название", 100),
                Validator.requireNonNegativeMoney(dto.pricePerHour(), "Цена за час"),
                Validator.requireInRange(dto.totalQuantity(), "Количество", 1, 1_000),
                dto.active() == null || dto.active());
    }

    private static EquipmentDto toDto(Equipment equipment) {
        return new EquipmentDto(equipment.id(), equipment.locationId(), equipment.name(),
                equipment.pricePerHour(), equipment.totalQuantity(), equipment.active());
    }
}
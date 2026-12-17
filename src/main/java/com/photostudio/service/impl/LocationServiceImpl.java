package com.photostudio.service.impl;

import com.photostudio.dao.LocationDao;
import com.photostudio.dto.LocationDto;
import com.photostudio.exception.EntityNotFoundException;
import com.photostudio.model.Location;
import com.photostudio.service.LocationService;
import com.photostudio.util.Validator;

import java.util.List;

public class LocationServiceImpl implements LocationService {

    private final LocationDao locationDao;

    public LocationServiceImpl(LocationDao locationDao) {
        this.locationDao = locationDao;
    }

    @Override
    public List<LocationDto> getAll() {
        return locationDao.findAll().stream().map(LocationServiceImpl::toDto).toList();
    }

    @Override
    public LocationDto get(long id) {
        return locationDao.findById(id)
                .map(LocationServiceImpl::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Локация", id));
    }

    @Override
    public LocationDto create(LocationDto dto) {
        return toDto(locationDao.create(toEntity(null, dto)));
    }

    @Override
    public LocationDto update(long id, LocationDto dto) {
        Location location = toEntity(id, dto);
        if (!locationDao.update(location)) {
            throw new EntityNotFoundException("Локация", id);
        }
        return toDto(location);
    }

    @Override
    public void delete(long id) {
        if (!locationDao.delete(id)) {
            throw new EntityNotFoundException("Локация", id);
        }
    }

    private static Location toEntity(Long id, LocationDto dto) {
        return new Location(id,
                Validator.requireText(dto.name(), "Название", 100),
                Validator.requireText(dto.address(), "Адрес", 255),
                Validator.optionalPhone(dto.phone(), "Телефон"));
    }

    private static LocationDto toDto(Location location) {
        return new LocationDto(location.id(), location.name(), location.address(), location.phone());
    }
}
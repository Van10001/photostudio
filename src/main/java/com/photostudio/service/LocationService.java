package com.photostudio.service;

import com.photostudio.dto.LocationDto;

import java.util.List;

public interface LocationService {
    List<LocationDto> getAll();

    LocationDto get(long id);

    LocationDto create(LocationDto dto);

    LocationDto update(long id, LocationDto dto);

    void delete(long id);
}
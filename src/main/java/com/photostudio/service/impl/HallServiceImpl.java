package com.photostudio.service.impl;

import com.photostudio.dao.HallDao;
import com.photostudio.dao.LocationDao;
import com.photostudio.dto.HallDto;
import com.photostudio.dto.HallFilter;
import com.photostudio.dto.PageResult;
import com.photostudio.exception.EntityNotFoundException;
import com.photostudio.exception.ValidationException;
import com.photostudio.model.Hall;
import com.photostudio.service.HallService;
import com.photostudio.util.Validator;

import java.util.List;

public class HallServiceImpl implements HallService {

    private static final int MAX_PAGE_SIZE = 100;

    private final HallDao hallDao;
    private final LocationDao locationDao;

    public HallServiceImpl(HallDao hallDao, LocationDao locationDao) {
        this.hallDao = hallDao;
        this.locationDao = locationDao;
    }

    @Override
    public PageResult<HallDto> search(HallFilter filter) {
        validateFilter(filter);
        List<HallDto> items = hallDao.search(filter).stream().map(HallServiceImpl::toDto).toList();
        return new PageResult<>(items, hallDao.count(filter), filter.page(), filter.size());
    }

    @Override
    public HallDto get(long id) {
        return hallDao.findById(id)
                .map(HallServiceImpl::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Зал", id));
    }

    @Override
    public HallDto create(HallDto dto) {
        return toDto(hallDao.create(toEntity(null, dto)));
    }

    @Override
    public HallDto update(long id, HallDto dto) {
        Hall hall = toEntity(id, dto);
        if (!hallDao.update(hall)) {
            throw new EntityNotFoundException("Зал", id);
        }
        return toDto(hall);
    }

    @Override
    public void delete(long id) {
        if (!hallDao.delete(id)) {
            throw new EntityNotFoundException("Зал", id);
        }
    }

    private Hall toEntity(Long id, HallDto dto) {
        long locationId = Validator.requireId(dto.locationId(), "Локация");
        if (locationDao.findById(locationId).isEmpty()) {
            throw new ValidationException("Указанная локация не найдена");
        }
        return new Hall(id, locationId,
                Validator.requireText(dto.name(), "Название", 100),
                Validator.optionalText(dto.description(), "Описание", 500),
                Validator.requireInRange(dto.areaSqm(), "Площадь, м²", 1, 10_000),
                Validator.requireInRange(dto.capacity(), "Вместимость", 1, 1_000),
                Validator.requirePositiveMoney(dto.pricePerHour(), "Цена за час"),
                dto.active() == null || dto.active());
    }

    private static void validateFilter(HallFilter filter) {
        if (filter.size() > MAX_PAGE_SIZE) {
            throw new ValidationException("Размер страницы не может быть больше " + MAX_PAGE_SIZE);
        }
        if (filter.query() != null && filter.query().length() > 100) {
            throw new ValidationException("Строка поиска слишком длинная");
        }
        if (filter.minCapacity() != null && filter.minCapacity() < 1) {
            throw new ValidationException("Минимальная вместимость должна быть не меньше 1");
        }
        if (filter.maxPrice() != null && filter.maxPrice().signum() < 0) {
            throw new ValidationException("Максимальная цена не может быть отрицательной");
        }
    }

    private static HallDto toDto(Hall hall) {
        return new HallDto(hall.id(), hall.locationId(), hall.name(), hall.description(),
                hall.areaSqm(), hall.capacity(), hall.pricePerHour(), hall.active());
    }
}
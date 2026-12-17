package com.photostudio.service;

import com.photostudio.dto.HallDto;
import com.photostudio.dto.HallFilter;
import com.photostudio.dto.PageResult;

public interface HallService {
    PageResult<HallDto> search(HallFilter filter);

    HallDto get(long id);

    HallDto create(HallDto dto);

    HallDto update(long id, HallDto dto);

    void delete(long id);
}
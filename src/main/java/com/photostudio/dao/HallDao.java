package com.photostudio.dao;

import com.photostudio.dto.HallFilter;
import com.photostudio.model.Hall;

import java.util.List;
import java.util.Optional;

public interface HallDao {
    Hall create(Hall hall);

    Optional<Hall> findById(long id);

    List<Hall> search(HallFilter filter);

    long count(HallFilter filter);

    boolean update(Hall hall);

    boolean delete(long id);
}
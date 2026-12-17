package com.photostudio.dao;

import com.photostudio.model.Location;

import java.util.List;
import java.util.Optional;

public interface LocationDao {
    Location create(Location location);

    Optional<Location> findById(long id);

    List<Location> findAll();

    boolean update(Location location);

    boolean delete(long id);
}
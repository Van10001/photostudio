package com.photostudio.dao;

import com.photostudio.model.Role;
import com.photostudio.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {
    User create(User user);

    Optional<User> findById(long id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    boolean updateRole(long id, Role role);
}
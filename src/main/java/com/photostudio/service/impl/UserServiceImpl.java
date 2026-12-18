package com.photostudio.service.impl;

import com.photostudio.dao.UserDao;
import com.photostudio.dto.UserDto;
import com.photostudio.exception.EntityNotFoundException;
import com.photostudio.exception.ForbiddenException;
import com.photostudio.exception.ValidationException;
import com.photostudio.model.Role;
import com.photostudio.service.UserService;

import java.util.List;

public class UserServiceImpl implements UserService {

    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public List<UserDto> getAll() {
        return userDao.findAll().stream().map(UserDto::from).toList();
    }

    @Override
    public UserDto changeRole(long id, Role role, long actingUserId) {
        if (role == null) {
            throw new ValidationException("Укажите роль: CLIENT, MANAGER или ADMIN");
        }
        if (id == actingUserId) {
            // Защита от ситуации, когда единственный администратор лишает себя прав
            throw new ForbiddenException("Нельзя изменить собственную роль");
        }
        var user = userDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Пользователь", id));
        userDao.updateRole(id, role);
        return UserDto.from(new com.photostudio.model.User(user.id(), user.email(), user.fullName(),
                user.phone(), user.passwordSalt(), user.passwordHash(), role));
    }
}
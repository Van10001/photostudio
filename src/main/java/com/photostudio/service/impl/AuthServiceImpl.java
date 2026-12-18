package com.photostudio.service.impl;

import com.photostudio.dao.UserDao;
import com.photostudio.dto.LoginRequest;
import com.photostudio.dto.RegisterRequest;
import com.photostudio.dto.UserDto;
import com.photostudio.exception.ConflictException;
import com.photostudio.exception.UnauthorizedException;
import com.photostudio.exception.ValidationException;
import com.photostudio.model.Role;
import com.photostudio.model.User;
import com.photostudio.service.AuthService;
import com.photostudio.util.PasswordHasher;
import com.photostudio.util.Validator;

import java.util.Locale;

public class AuthServiceImpl implements AuthService {

    private final UserDao userDao;

    public AuthServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserDto register(RegisterRequest request) {
        String email = Validator.requireEmail(request.email(), "Email");
        String fullName = Validator.requireText(request.fullName(), "Имя", 100);
        String phone = Validator.optionalPhone(request.phone(), "Телефон");
        String password = Validator.requirePassword(request.password());

        if (userDao.findByEmail(email).isPresent()) {
            throw new ConflictException("Пользователь с таким email уже зарегистрирован");
        }
        PasswordHasher.Hashed hashed = PasswordHasher.hash(password);
        // Роль всегда CLIENT: повысить её может только администратор
        User created = userDao.create(new User(null, email, fullName, phone,
                hashed.salt(), hashed.hash(), Role.CLIENT));
        return UserDto.from(created);
    }

    @Override
    public UserDto login(LoginRequest request) {
        if (request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().isEmpty()) {
            throw new ValidationException("Укажите email и пароль");
        }
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        // Одно и то же сообщение для «нет такого пользователя» и «неверный пароль»,
        // чтобы нельзя было узнать, зарегистрирован ли email
        return userDao.findByEmail(email)
                .filter(user -> PasswordHasher.verify(request.password(), user.passwordSalt(), user.passwordHash()))
                .map(UserDto::from)
                .orElseThrow(() -> new UnauthorizedException("Неверный email или пароль"));
    }
}
package com.photostudio.service;

import com.photostudio.dto.LoginRequest;
import com.photostudio.dto.RegisterRequest;
import com.photostudio.dto.UserDto;

public interface AuthService {
    UserDto register(RegisterRequest request);

    UserDto login(LoginRequest request);
}
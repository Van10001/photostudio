package com.photostudio.service;

import com.photostudio.dto.UserDto;
import com.photostudio.model.Role;

import java.util.List;

public interface UserService {
    List<UserDto> getAll();

    UserDto changeRole(long id, Role role, long actingUserId);
}

package com.photostudio.dto;

import com.photostudio.model.Role;
import com.photostudio.model.User;

import java.io.Serializable;

public record UserDto(Long id, String email, String fullName, String phone, Role role)
        implements Serializable {

    public static UserDto from(User user) {
        return new UserDto(user.id(), user.email(), user.fullName(), user.phone(), user.role());
    }
}
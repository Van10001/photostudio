package com.photostudio.model;

public record User(Long id, String email, String fullName, String phone,
                   String passwordSalt, String passwordHash, Role role) {
}
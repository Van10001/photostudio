package com.photostudio.dto;

public record RegisterRequest(String email, String fullName, String phone, String password) {
}
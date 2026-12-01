package com.lifequest.dto;

public record AuthResponse(
        String token,
        String tokenType,
        Long userId,
        String email
) {}
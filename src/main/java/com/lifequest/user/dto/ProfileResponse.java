package com.lifequest.user.dto;



import java.time.OffsetDateTime;
import java.util.UUID;

public record ProfileResponse(
        UUID userId,
        String bio,
        String avatarUrl,
        String timezone,
        boolean onboardingCompleted,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
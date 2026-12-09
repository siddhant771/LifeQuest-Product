package com.lifequest.goal.dto;

import com.lifequest.goal.entity.GoalStatus;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record GoalResponse(
        UUID id,
        UUID userId,
        String title,
        String description,
        String category,
        String currentLevel,
        String targetOutcome,
        LocalDate startDate,
        LocalDate targetDate,
        Integer dailyMinutes,
        GoalStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
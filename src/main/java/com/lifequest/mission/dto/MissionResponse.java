package com.lifequest.mission.dto;

import com.lifequest.mission.entity.MissionDifficulty;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.entity.MissionType;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record MissionResponse(
        UUID id,
        UUID goalId,
        UUID weeklyTargetId,
        String title,
        String description,
        MissionType missionType,
        MissionDifficulty difficulty,
        Integer estimatedMinutes,
        LocalDate scheduledDate,
        LocalDate dueDate,
        MissionStatus status,
        Integer xpReward,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime completedAt
) {}
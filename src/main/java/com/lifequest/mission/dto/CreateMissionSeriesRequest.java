package com.lifequest.mission.dto;

import com.lifequest.mission.entity.MissionDifficulty;
import com.lifequest.mission.entity.MissionType;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public record CreateMissionSeriesRequest(
    @NotNull UUID goalId, UUID weeklyTargetId,
    @NotBlank @Size(max = 150) String title,
    @Size(max = 2000) String description,
    @NotNull MissionType missionType, @NotNull MissionDifficulty difficulty,
    @NotNull @Min(1) @Max(1440) Integer estimatedMinutes,
    @NotNull LocalDate scheduledDate, LocalDate dueDate,
    @NotNull @Min(0) @Max(500) Integer xpReward,
    @NotBlank @Pattern(regexp = "DAILY|WEEKLY|WEEKDAYS") String repeatPattern,
    @Min(2) @Max(30) int occurrences
) {}

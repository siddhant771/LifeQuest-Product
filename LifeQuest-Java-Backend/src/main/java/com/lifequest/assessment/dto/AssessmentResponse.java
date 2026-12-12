package com.lifequest.assessment.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AssessmentResponse(
        UUID id, UUID goalId, int confidenceLevel, int hoursPerWeek,
        String experienceLevel, String baselineNotes, LocalDate targetDate,
        OffsetDateTime createdAt, String recommendedWeeklyLoad
) {}
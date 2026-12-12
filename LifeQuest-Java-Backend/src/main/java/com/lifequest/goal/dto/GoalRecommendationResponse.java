package com.lifequest.goal.dto;

import java.time.LocalDate;
import java.util.UUID;

/** An explainable, advisory next step. Applying it always remains a user decision. */
public record GoalRecommendationResponse(
        String code,
        String title,
        String explanation,
        String action,
        UUID missionId,
        LocalDate suggestedDate
) {}


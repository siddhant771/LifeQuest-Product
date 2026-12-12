package com.lifequest.proof.dto;

public record ProgressSummaryResponse(
        int totalXp,
        int level,
        int xpIntoLevel,
        int xpToNextLevel,
        long verifiedMissions,
        int currentStreakDays
) {}

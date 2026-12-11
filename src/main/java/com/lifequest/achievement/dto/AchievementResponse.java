package com.lifequest.achievement.dto;

public record AchievementResponse(
        String key,
        String title,
        String description,
        String icon,
        int threshold,
        int currentValue,
        boolean unlocked,
        String unlockedAt
) {}

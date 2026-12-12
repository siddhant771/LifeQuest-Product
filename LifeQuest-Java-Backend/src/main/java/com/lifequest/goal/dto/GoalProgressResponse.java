package com.lifequest.goal.dto;

public record GoalProgressResponse(
        long totalMissions,
        long completedMissions,
        long inProgressMissions,
        long pendingMissions,
        long submittedMissions,
        long skippedMissions,
        int completionPercentage
) {}

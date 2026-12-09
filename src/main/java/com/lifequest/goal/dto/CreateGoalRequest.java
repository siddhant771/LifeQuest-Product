package com.lifequest.goal.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CreateGoalRequest(

        @NotBlank(message = "Goal title is required")
        @Size(max = 150)
        String title,

        @Size(max = 1000)
        String description,

        @NotBlank(message = "Category is required")
        @Size(max = 50)
        String category,

        @Size(max = 50)
        String currentLevel,

        @Size(max = 500)
        String targetOutcome,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        LocalDate targetDate,

        @NotNull(message = "Daily minutes are required")
        @Min(1)
        @Max(1440)
        Integer dailyMinutes

) {}
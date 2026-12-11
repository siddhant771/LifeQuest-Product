package com.lifequest.assessment.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record AssessmentRequest(
        @NotNull @Min(1) @Max(5) Integer confidenceLevel,
        @NotNull @Min(1) @Max(168) Integer hoursPerWeek,
        @NotBlank @Pattern(regexp = "BEGINNER|INTERMEDIATE|ADVANCED") String experienceLevel,
        @Size(max = 2000) String baselineNotes,
        @FutureOrPresent LocalDate targetDate
) {}
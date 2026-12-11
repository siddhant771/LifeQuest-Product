package com.lifequest.roadmap.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;
public record CreateRoadmapRequest(@NotNull UUID goalId,@NotBlank @Size(max=150) String title,
 @Size(max=1000) String description,@NotNull LocalDate startDate,LocalDate targetDate) {}
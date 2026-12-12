package com.lifequest.milestone.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;
public record CreateMilestoneRequest(@NotNull UUID roadmapId,@NotBlank @Size(max=150) String title,
 @Size(max=1000) String description,@NotNull @Min(1) Integer sequenceNumber,@NotNull LocalDate startDate,LocalDate targetDate) {}
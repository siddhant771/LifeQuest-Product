package com.lifequest.weeklytarget.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;
public record CreateWeeklyTargetRequest(@NotNull UUID milestoneId,@NotBlank @Size(max=150) String title,
 @Size(max=1000) String description,@NotNull @Min(1) Integer weekNumber,
 @NotNull LocalDate startDate,@NotNull LocalDate endDate) {}
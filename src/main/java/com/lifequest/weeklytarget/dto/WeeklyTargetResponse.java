package com.lifequest.weeklytarget.dto;
import com.lifequest.weeklytarget.entity.WeeklyTargetStatus;
import java.time.*;
import java.util.UUID;
public record WeeklyTargetResponse(UUID id,UUID milestoneId,String title,String description,Integer weekNumber,
 LocalDate startDate,LocalDate endDate,WeeklyTargetStatus status,OffsetDateTime createdAt,OffsetDateTime updatedAt) {}
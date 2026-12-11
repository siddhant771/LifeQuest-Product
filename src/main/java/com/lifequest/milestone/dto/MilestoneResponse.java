package com.lifequest.milestone.dto;
import com.lifequest.milestone.entity.MilestoneStatus;
import java.time.*;
import java.util.UUID;
public record MilestoneResponse(UUID id,UUID roadmapId,String title,String description,Integer sequenceNumber,
 LocalDate startDate,LocalDate targetDate,MilestoneStatus status,OffsetDateTime createdAt,OffsetDateTime updatedAt) {}
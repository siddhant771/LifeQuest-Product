package com.lifequest.roadmap.dto;
import com.lifequest.roadmap.entity.RoadmapStatus;
import java.time.*;
import java.util.UUID;
public record RoadmapResponse(UUID id,UUID goalId,String title,String description,Integer version,RoadmapStatus status,
 LocalDate startDate,LocalDate targetDate,OffsetDateTime createdAt,OffsetDateTime updatedAt) {}
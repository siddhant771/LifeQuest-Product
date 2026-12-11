package com.lifequest.mission.entity;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "missions")
public class Mission {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "goal_id", nullable = false)
    private UUID goalId;

    @Column(name = "weekly_target_id")
    private UUID weeklyTargetId;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "mission_type", nullable = false, length = 20)
    private MissionType missionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MissionDifficulty difficulty;

    @Column(name = "estimated_minutes", nullable = false)
    private Integer estimatedMinutes;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MissionStatus status;

    @Column(name = "xp_reward", nullable = false)
    private Integer xpReward;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    protected Mission() {}

    public static Mission create(
            UUID goalId,
            UUID weeklyTargetId,
            String title,
            String description,
            MissionType missionType,
            MissionDifficulty difficulty,
            Integer estimatedMinutes,
            LocalDate scheduledDate,
            LocalDate dueDate,
            Integer xpReward
    ) {
        Mission mission = new Mission();
        mission.id = UUID.randomUUID();
        mission.goalId = goalId;
        mission.weeklyTargetId = weeklyTargetId;
        mission.title = title.trim();
        mission.description = description;
        mission.missionType = missionType;
        mission.difficulty = difficulty;
        mission.estimatedMinutes = estimatedMinutes;
        mission.scheduledDate = scheduledDate;
        mission.dueDate = dueDate;
        mission.status = MissionStatus.PENDING;
        mission.xpReward = xpReward;
        mission.createdAt = OffsetDateTime.now();
        mission.updatedAt = mission.createdAt;
        return mission;
    }

    public UUID getId() { return id; }
    public UUID getGoalId() { return goalId; }
    public UUID getWeeklyTargetId() { return weeklyTargetId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public MissionType getMissionType() { return missionType; }
    public MissionDifficulty getDifficulty() { return difficulty; }
    public Integer getEstimatedMinutes() { return estimatedMinutes; }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public LocalDate getDueDate() { return dueDate; }
    public MissionStatus getStatus() { return status; }
    public Integer getXpReward() { return xpReward; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public OffsetDateTime getCompletedAt() { return completedAt; }

    public void setWeeklyTargetId(UUID weeklyTargetId) { this.weeklyTargetId = weeklyTargetId; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setMissionType(MissionType missionType) { this.missionType = missionType; }
    public void setDifficulty(MissionDifficulty difficulty) { this.difficulty = difficulty; }
    public void setEstimatedMinutes(Integer estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }
    public void setScheduledDate(LocalDate scheduledDate) { this.scheduledDate = scheduledDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setXpReward(Integer xpReward) { this.xpReward = xpReward; }
    public void setStatus(MissionStatus status) { this.status = status; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setCompletedAt(OffsetDateTime completedAt) { this.completedAt = completedAt; }
}
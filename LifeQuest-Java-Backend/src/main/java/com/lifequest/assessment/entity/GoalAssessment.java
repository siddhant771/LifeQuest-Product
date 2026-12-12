package com.lifequest.assessment.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "goal_assessments")
public class GoalAssessment {
    @Id
    private UUID id;
    @Column(name = "goal_id", nullable = false)
    private UUID goalId;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "confidence_level", nullable = false)
    private Integer confidenceLevel;
    @Column(name = "hours_per_week", nullable = false)
    private Integer hoursPerWeek;
    @Column(name = "experience_level", nullable = false, length = 20)
    private String experienceLevel;
    @Column(name = "baseline_notes", length = 2000)
    private String baselineNotes;
    @Column(name = "target_date")
    private LocalDate targetDate;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected GoalAssessment() {}

    public static GoalAssessment create(UUID goalId, UUID userId, int confidenceLevel,
            int hoursPerWeek, String experienceLevel, String baselineNotes, LocalDate targetDate) {
        GoalAssessment assessment = new GoalAssessment();
        assessment.id = UUID.randomUUID();
        assessment.goalId = goalId;
        assessment.userId = userId;
        assessment.confidenceLevel = confidenceLevel;
        assessment.hoursPerWeek = hoursPerWeek;
        assessment.experienceLevel = experienceLevel;
        assessment.baselineNotes = baselineNotes;
        assessment.targetDate = targetDate;
        assessment.createdAt = OffsetDateTime.now();
        return assessment;
    }

    public UUID getId() { return id; }
    public UUID getGoalId() { return goalId; }
    public UUID getUserId() { return userId; }
    public Integer getConfidenceLevel() { return confidenceLevel; }
    public Integer getHoursPerWeek() { return hoursPerWeek; }
    public String getExperienceLevel() { return experienceLevel; }
    public String getBaselineNotes() { return baselineNotes; }
    public LocalDate getTargetDate() { return targetDate; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
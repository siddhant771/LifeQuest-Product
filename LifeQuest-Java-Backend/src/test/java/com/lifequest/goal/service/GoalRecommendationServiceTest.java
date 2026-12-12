package com.lifequest.goal.service;

import com.lifequest.assessment.entity.GoalAssessment;
import com.lifequest.assessment.repository.GoalAssessmentRepository;
import com.lifequest.goal.entity.Goal;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.mission.entity.Mission;
import com.lifequest.mission.entity.MissionDifficulty;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.entity.MissionType;
import com.lifequest.mission.repository.MissionRepository;
import com.lifequest.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GoalRecommendationServiceTest {
    private GoalRepository goals;
    private MissionRepository missions;
    private GoalAssessmentRepository assessments;
    private UserProfileRepository profiles;
    private GoalRecommendationService service;
    private UUID userId;
    private UUID goalId;

    @BeforeEach
    void setUp() {
        goals = mock(GoalRepository.class);
        missions = mock(MissionRepository.class);
        assessments = mock(GoalAssessmentRepository.class);
        profiles = mock(UserProfileRepository.class);
        service = new GoalRecommendationService(goals, missions, assessments, profiles,
                Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC));
        userId = UUID.randomUUID();
        goalId = UUID.randomUUID();
        Goal goal = mock(Goal.class);
        when(goal.getUserId()).thenReturn(userId);
        when(goals.findById(goalId)).thenReturn(Optional.of(goal));
        when(missions.findByGoalIdOrderByScheduledDateAscCreatedAtAsc(goalId)).thenReturn(List.of());
        when(assessments.findByGoalIdAndUserIdOrderByCreatedAtDesc(goalId, userId)).thenReturn(List.of());
    }

    @Test
    void recommendsAUserApprovedRescheduleForOverdueMission() {
        Mission overdue = Mission.create(goalId, null, "Review algebra", null, MissionType.DAILY,
                MissionDifficulty.EASY, 30, LocalDate.parse("2026-12-10"), null, 10);
        when(missions.findByGoalIdOrderByScheduledDateAscCreatedAtAsc(goalId)).thenReturn(List.of(overdue));

        var recommendation = service.getForGoal(userId, goalId).getFirst();

        assertEquals("RESCHEDULE_OVERDUE", recommendation.code());
        assertEquals("RESCHEDULE", recommendation.action());
        assertEquals(overdue.getId(), recommendation.missionId());
        assertEquals(LocalDate.parse("2026-12-14"), recommendation.suggestedDate());
        assertEquals(MissionStatus.PENDING, overdue.getStatus());
        verify(missions, never()).save(any());
    }

    @Test
    void rejectsGoalsOwnedByAnotherUserBeforeReadingMissions() {
        when(goals.findById(goalId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.getForGoal(userId, goalId));
        verifyNoInteractions(missions, assessments);
    }

    @Test
    void returnsMomentumAdviceWhenThereAreNoOverdueMissions() {
        var advice = service.getForGoal(userId, goalId);

        assertEquals(1, advice.size());
        assertEquals("KEEP_MOMENTUM", advice.getFirst().code());
    }
}


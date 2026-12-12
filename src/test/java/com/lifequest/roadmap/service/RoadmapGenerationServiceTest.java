package com.lifequest.roadmap.service;

import com.lifequest.assessment.entity.GoalAssessment;
import com.lifequest.assessment.repository.GoalAssessmentRepository;
import com.lifequest.goal.dto.CreateGoalRequest;
import com.lifequest.goal.entity.Goal;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.milestone.entity.Milestone;
import com.lifequest.milestone.repository.MilestoneRepository;
import com.lifequest.roadmap.entity.Roadmap;
import com.lifequest.roadmap.repository.RoadmapRepository;
import com.lifequest.weeklytarget.entity.WeeklyTarget;
import com.lifequest.weeklytarget.repository.WeeklyTargetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoadmapGenerationServiceTest {
    @Mock GoalRepository goals;
    @Mock GoalAssessmentRepository assessments;
    @Mock RoadmapRepository roadmaps;
    @Mock MilestoneRepository milestones;
    @Mock WeeklyTargetRepository weeklyTargets;

    private RoadmapGenerationService service;
    private UUID userId;
    private UUID goalId;
    private Goal goal;

    @BeforeEach
    void setUp() {
        service = new RoadmapGenerationService(goals, assessments, roadmaps, milestones, weeklyTargets);
        userId = UUID.randomUUID();
        LocalDate start = LocalDate.now();
        goal = Goal.create(userId, new CreateGoalRequest(
                "Prepare for GATE CS", "Prepare for the computer science exam", "EXAM",
                "BEGINNER", "Be ready for the GATE CS exam", start, start.plusDays(20), 120));
        goalId = goal.getId();

        when(goals.findById(goalId)).thenReturn(Optional.of(goal));
        when(roadmaps.findTopByGoalIdOrderByVersionDesc(goalId)).thenReturn(Optional.empty());
        when(roadmaps.save(any(Roadmap.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(milestones.save(any(Milestone.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(weeklyTargets.save(any(WeeklyTarget.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void generatesExamSpecificPhasesAndWeeklyActions() {
        GoalAssessment assessment = GoalAssessment.create(goalId, userId, 2, 10,
                "BEGINNER", "Needs practice in core subjects", LocalDate.now().plusDays(20));
        when(assessments.findByGoalIdAndUserIdOrderByCreatedAtDesc(goalId, userId))
                .thenReturn(List.of(assessment));

        UUID roadmapId = service.generate(userId, goalId);

        assertNotNull(roadmapId);
        ArgumentCaptor<Milestone> milestoneCaptor = ArgumentCaptor.forClass(Milestone.class);
        verify(milestones, times(3)).save(milestoneCaptor.capture());
        List<Milestone> generated = milestoneCaptor.getAllValues();
        assertEquals("Map the syllabus and build foundations", generated.get(0).getTitle());
        assertEquals("Practice topics and strengthen weak areas", generated.get(1).getTitle());
        assertEquals("Revise and measure exam readiness", generated.get(2).getTitle());

        ArgumentCaptor<WeeklyTarget> weeklyCaptor = ArgumentCaptor.forClass(WeeklyTarget.class);
        verify(weeklyTargets, times(3)).save(weeklyCaptor.capture());
        assertTrue(weeklyCaptor.getAllValues().get(0).getTitle().contains("syllabus"));
        assertTrue(weeklyCaptor.getAllValues().get(0).getDescription().contains("10 hours"));
    }

    @Test
    void doesNotGenerateRoadmapForAnotherUsersGoal() {
        assertThrows(IllegalArgumentException.class, () -> service.generate(UUID.randomUUID(), goalId));

        verifyNoInteractions(assessments, roadmaps, milestones, weeklyTargets);
    }

    @Test
    void requiresAssessmentBeforeGeneratingRoadmap() {
        when(assessments.findByGoalIdAndUserIdOrderByCreatedAtDesc(goalId, userId)).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () -> service.generate(userId, goalId));

        verifyNoInteractions(roadmaps, milestones, weeklyTargets);
    }
}

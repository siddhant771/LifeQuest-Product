package com.lifequest.goal.service;

import com.lifequest.goal.entity.Goal;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.mission.entity.Mission;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.repository.MissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GoalProgressServiceTest {

    private GoalRepository goalRepository;
    private MissionRepository missionRepository;
    private GoalProgressService service;
    private UUID userId;
    private UUID goalId;

    @BeforeEach
    void setUp() {
        goalRepository = mock(GoalRepository.class);
        missionRepository = mock(MissionRepository.class);
        service = new GoalProgressService(goalRepository, missionRepository);
        userId = UUID.randomUUID();
        goalId = UUID.randomUUID();

        Goal goal = mock(Goal.class);
        when(goal.getUserId()).thenReturn(userId);
        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));
    }

    @Test
    void calculatesProgressFromVerifiedMissionsOnly() {
        when(missionRepository.findByGoalIdOrderByScheduledDateAscCreatedAtAsc(goalId))
                .thenReturn(List.of(
                        mission(MissionStatus.COMPLETED),
                        mission(MissionStatus.COMPLETED),
                        mission(MissionStatus.IN_PROGRESS),
                        mission(MissionStatus.PENDING),
                        mission(MissionStatus.SUBMITTED),
                        mission(MissionStatus.SKIPPED)
                ));

        var result = service.getProgress(userId, goalId);

        assertEquals(6, result.totalMissions());
        assertEquals(2, result.completedMissions());
        assertEquals(1, result.inProgressMissions());
        assertEquals(1, result.pendingMissions());
        assertEquals(1, result.submittedMissions());
        assertEquals(1, result.skippedMissions());
        assertEquals(33, result.completionPercentage());
    }

    @Test
    void emptyGoalHasZeroPercentProgress() {
        when(missionRepository.findByGoalIdOrderByScheduledDateAscCreatedAtAsc(goalId))
                .thenReturn(List.of());

        var result = service.getProgress(userId, goalId);

        assertEquals(0, result.totalMissions());
        assertEquals(0, result.completionPercentage());
    }

    @Test
    void rejectsGoalOwnedByAnotherUser() {
        when(goalRepository.findById(goalId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.getProgress(userId, goalId));
        verifyNoInteractions(missionRepository);
    }

    private Mission mission(MissionStatus status) {
        Mission mission = mock(Mission.class);
        when(mission.getStatus()).thenReturn(status);
        return mission;
    }
}

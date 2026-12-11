package com.lifequest.mission.service;

import com.lifequest.goal.entity.Goal;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.milestone.repository.MilestoneRepository;
import com.lifequest.mission.dto.UpdateMissionRequest;
import com.lifequest.mission.entity.Mission;
import com.lifequest.mission.entity.MissionDifficulty;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.entity.MissionType;
import com.lifequest.mission.repository.MissionRepository;
import com.lifequest.roadmap.repository.RoadmapRepository;
import com.lifequest.weeklytarget.repository.WeeklyTargetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class MissionServiceTest {

    private MissionRepository missionRepository;
    private GoalRepository goalRepository;
    private MissionService service;
    private UUID userId;
    private UUID goalId;
    private UUID missionId;
    private Mission mission;

    @BeforeEach
    void setUp() {
        missionRepository = mock(MissionRepository.class);
        goalRepository = mock(GoalRepository.class);
        service = new MissionService(
                missionRepository,
                goalRepository,
                mock(WeeklyTargetRepository.class),
                mock(MilestoneRepository.class),
                mock(RoadmapRepository.class)
        );

        userId = UUID.randomUUID();
        goalId = UUID.randomUUID();
        missionId = UUID.randomUUID();
        Goal goal = mock(Goal.class);
        when(goal.getUserId()).thenReturn(userId);
        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));

        mission = mock(Mission.class);
        when(mission.getGoalId()).thenReturn(goalId);
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(mission));
    }

    @Test
    void submittedMissionCannotBeEdited() {
        when(mission.getStatus()).thenReturn(MissionStatus.SUBMITTED);

        assertThrows(IllegalArgumentException.class,
                () -> service.update(userId, missionId, validRequest()));
        verify(missionRepository, never()).save(any());
    }

    @Test
    void completedMissionCannotBeEdited() {
        when(mission.getStatus()).thenReturn(MissionStatus.COMPLETED);

        assertThrows(IllegalArgumentException.class,
                () -> service.update(userId, missionId, validRequest()));
        verify(missionRepository, never()).save(any());
    }

    @Test
    void dueDateCannotPrecedeNewScheduledDate() {
        when(mission.getStatus()).thenReturn(MissionStatus.PENDING);
        UpdateMissionRequest request = new UpdateMissionRequest(
                null, "Edited", null, MissionType.DAILY, MissionDifficulty.EASY,
                30, LocalDate.parse("2026-12-20"), LocalDate.parse("2026-12-19"), 10
        );

        assertThrows(IllegalArgumentException.class,
                () -> service.update(userId, missionId, request));
        verify(missionRepository, never()).save(any());
    }

    private UpdateMissionRequest validRequest() {
        return new UpdateMissionRequest(
                null, "Edited", "Updated details", MissionType.DAILY, MissionDifficulty.EASY,
                30, LocalDate.parse("2026-12-20"), null, 10
        );
    }
}

package com.lifequest.mission.service;

import com.lifequest.goal.entity.Goal;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.milestone.repository.MilestoneRepository;
import com.lifequest.mission.dto.UpdateMissionRequest;
import com.lifequest.mission.dto.CreateMissionSeriesRequest;
import com.lifequest.mission.entity.Mission;
import com.lifequest.mission.entity.MissionDifficulty;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.entity.MissionType;
import com.lifequest.mission.repository.MissionRepository;
import com.lifequest.roadmap.repository.RoadmapRepository;
import com.lifequest.weeklytarget.repository.WeeklyTargetRepository;
import com.lifequest.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import java.util.List;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;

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
                mock(RoadmapRepository.class),
                mock(UserProfileRepository.class)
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


    @Test
    void dailySeriesCreatesRequestedNumberOfMissionsOnConsecutiveDates() {
        when(missionRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        CreateMissionSeriesRequest request = new CreateMissionSeriesRequest(
                goalId, null, "Read", null, MissionType.DAILY, MissionDifficulty.EASY,
                20, LocalDate.parse("2026-12-14"), null, 10, "DAILY", 4
        );

        var result = service.createSeries(userId, request);

        assertEquals(4, result.size());
        assertEquals(1, result.stream().map(item -> item.recurrenceSeriesId()).distinct().count());
        result.forEach(item -> assertNotNull(item.recurrenceSeriesId()));
        assertEquals(List.of(
                LocalDate.parse("2026-12-14"),
                LocalDate.parse("2026-12-15"),
                LocalDate.parse("2026-12-16"),
                LocalDate.parse("2026-12-17")
        ), result.stream().map(item -> item.scheduledDate()).toList());
    }

    @Test
    void weeklySeriesCreatesMissionsSevenDaysApart() {
        when(missionRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        CreateMissionSeriesRequest request = new CreateMissionSeriesRequest(
                goalId, null, "Workout", null, MissionType.DAILY, MissionDifficulty.EASY,
                30, LocalDate.parse("2026-12-14"), null, 10, "WEEKLY", 3
        );

        var result = service.createSeries(userId, request);

        assertEquals(1, result.stream().map(item -> item.recurrenceSeriesId()).distinct().count());
        assertEquals(List.of(
                LocalDate.parse("2026-12-14"),
                LocalDate.parse("2026-12-21"),
                LocalDate.parse("2026-12-28")
        ), result.stream().map(item -> item.scheduledDate()).toList());
    }


    @Test
    void cancellingSeriesSkipsOnlyFuturePendingOccurrences() {
        UUID seriesId = UUID.randomUUID();
        LocalDate today = LocalDate.now(java.time.ZoneOffset.UTC);
        Mission todayPending = Mission.create(goalId, null, "Read", null, MissionType.DAILY,
                MissionDifficulty.EASY, 20, today, null, 10);
        Mission futurePending = Mission.create(goalId, null, "Read", null, MissionType.DAILY,
                MissionDifficulty.EASY, 20, today.plusDays(1), null, 10);
        Mission futureCompleted = Mission.create(goalId, null, "Read", null, MissionType.DAILY,
                MissionDifficulty.EASY, 20, today.plusDays(2), null, 10);
        todayPending.setRecurrenceSeriesId(seriesId);
        futurePending.setRecurrenceSeriesId(seriesId);
        futureCompleted.setRecurrenceSeriesId(seriesId);
        futureCompleted.setStatus(MissionStatus.COMPLETED);
        when(missionRepository.findByRecurrenceSeriesIdOrderByScheduledDateAsc(seriesId))
                .thenReturn(java.util.List.of(todayPending, futurePending, futureCompleted));
        when(missionRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        int cancelled = service.cancelFutureSeriesOccurrences(userId, seriesId);

        assertEquals(1, cancelled);
        assertEquals(MissionStatus.PENDING, todayPending.getStatus());
        assertEquals(MissionStatus.SKIPPED, futurePending.getStatus());
        assertEquals(MissionStatus.COMPLETED, futureCompleted.getStatus());
        verify(missionRepository).saveAll(anyList());
    }

    private UpdateMissionRequest validRequest() {
        return new UpdateMissionRequest(
                null, "Edited", "Updated details", MissionType.DAILY, MissionDifficulty.EASY,
                30, LocalDate.parse("2026-12-20"), null, 10
        );
    }
}

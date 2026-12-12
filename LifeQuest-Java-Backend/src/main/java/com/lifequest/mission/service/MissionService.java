package com.lifequest.mission.service;

import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.milestone.repository.MilestoneRepository;
import com.lifequest.mission.dto.CreateMissionRequest;
import com.lifequest.mission.dto.MissionResponse;
import com.lifequest.mission.dto.UpdateMissionRequest;
import com.lifequest.mission.entity.Mission;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.repository.MissionRepository;
import com.lifequest.roadmap.repository.RoadmapRepository;
import com.lifequest.weeklytarget.repository.WeeklyTargetRepository;
import com.lifequest.user.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.DateTimeException;
import java.util.List;
import java.util.UUID;

@Service
public class MissionService {

    private final MissionRepository missionRepository;
    private final GoalRepository goalRepository;
    private final WeeklyTargetRepository weeklyTargetRepository;
    private final MilestoneRepository milestoneRepository;
    private final RoadmapRepository roadmapRepository;
    private final UserProfileRepository userProfileRepository;

    public MissionService(
            MissionRepository missionRepository,
            GoalRepository goalRepository,
            WeeklyTargetRepository weeklyTargetRepository,
            MilestoneRepository milestoneRepository,
            RoadmapRepository roadmapRepository,
            UserProfileRepository userProfileRepository
    ) {
        this.missionRepository = missionRepository;
        this.goalRepository = goalRepository;
        this.weeklyTargetRepository = weeklyTargetRepository;
        this.milestoneRepository = milestoneRepository;
        this.roadmapRepository = roadmapRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @Transactional
    public MissionResponse create(UUID userId, CreateMissionRequest request) {
        verifyGoalOwnership(userId, request.goalId());
        validateDates(request.scheduledDate(), request.dueDate());
        validateWeeklyTarget(request.goalId(), request.weeklyTargetId());

        Mission mission = Mission.create(
                request.goalId(), request.weeklyTargetId(), request.title(),
                request.description(), request.missionType(), request.difficulty(),
                request.estimatedMinutes(), request.scheduledDate(), request.dueDate(),
                request.xpReward()
        );
        return toResponse(missionRepository.save(mission));
    }

    @Transactional
    public List<MissionResponse> createSeries(UUID userId, com.lifequest.mission.dto.CreateMissionSeriesRequest request) {
        verifyGoalOwnership(userId, request.goalId());
        validateDates(request.scheduledDate(), request.dueDate());
        validateWeeklyTarget(request.goalId(), request.weeklyTargetId());
        List<Mission> created = new java.util.ArrayList<>();
        UUID seriesId = UUID.randomUUID();
        LocalDate date = request.scheduledDate();
        int count = 0;
        while (count < request.occurrences()) {
            boolean weekday = date.getDayOfWeek() != java.time.DayOfWeek.SATURDAY && date.getDayOfWeek() != java.time.DayOfWeek.SUNDAY;
            if (!"WEEKDAYS".equals(request.repeatPattern()) || weekday) {
                Mission occurrence = Mission.create(request.goalId(), request.weeklyTargetId(), request.title(), request.description(), request.missionType(), request.difficulty(), request.estimatedMinutes(), date, request.dueDate(), request.xpReward());
                occurrence.setRecurrenceSeriesId(seriesId);
                created.add(occurrence);
                count++;
            }
            date = date.plusDays("WEEKLY".equals(request.repeatPattern()) ? 7 : 1);
        }
        if (request.dueDate() != null) {
            validateDates(created.get(created.size() - 1).getScheduledDate(), request.dueDate());
        }
        return missionRepository.saveAll(created).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<MissionResponse> getSeries(UUID userId, UUID seriesId) {
        List<Mission> series = missionRepository.findByRecurrenceSeriesIdOrderByScheduledDateAsc(seriesId);
        if (series.isEmpty()) throw new IllegalArgumentException("Recurring mission series not found");
        verifyGoalOwnership(userId, series.get(0).getGoalId());
        return series.stream().map(this::toResponse).toList();
    }

    @Transactional
    public int cancelFutureSeriesOccurrences(UUID userId, UUID seriesId) {
        List<Mission> series = missionRepository.findByRecurrenceSeriesIdOrderByScheduledDateAsc(seriesId);
        if (series.isEmpty()) throw new IllegalArgumentException("Recurring mission series not found");
        verifyGoalOwnership(userId, series.get(0).getGoalId());
        LocalDate today = LocalDate.now(userZone(userId));
        int cancelled = 0;
        for (Mission mission : series) {
            if (mission.getScheduledDate().isAfter(today) && mission.getStatus() == MissionStatus.PENDING) {
                mission.setStatus(MissionStatus.SKIPPED);
                mission.setUpdatedAt(OffsetDateTime.now());
                cancelled++;
            }
        }
        if (cancelled > 0) missionRepository.saveAll(series);
        return cancelled;
    }

    @Transactional
    public MissionResponse update(UUID userId, UUID missionId, UpdateMissionRequest request) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new IllegalArgumentException("Mission not found"));
        verifyGoalOwnership(userId, mission.getGoalId());

        if (mission.getStatus() != MissionStatus.PENDING) {
            throw new IllegalArgumentException("Only pending missions can be edited or rescheduled");
        }

        validateDates(request.scheduledDate(), request.dueDate());
        validateWeeklyTarget(mission.getGoalId(), request.weeklyTargetId());

        mission.setWeeklyTargetId(request.weeklyTargetId());
        mission.setTitle(request.title().trim());
        mission.setDescription(request.description());
        mission.setMissionType(request.missionType());
        mission.setDifficulty(request.difficulty());
        mission.setEstimatedMinutes(request.estimatedMinutes());
        mission.setScheduledDate(request.scheduledDate());
        mission.setDueDate(request.dueDate());
        mission.setXpReward(request.xpReward());
        mission.setUpdatedAt(OffsetDateTime.now());
        return toResponse(missionRepository.save(mission));
    }

    @Transactional(readOnly = true)
    public List<MissionResponse> getByGoal(UUID userId, UUID goalId) {
        verifyGoalOwnership(userId, goalId);
        return missionRepository.findByGoalIdOrderByScheduledDateAscCreatedAtAsc(goalId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<MissionResponse> getByDate(UUID userId, UUID goalId, LocalDate date) {
        verifyGoalOwnership(userId, goalId);
        return missionRepository.findByGoalIdAndScheduledDateOrderByCreatedAtAsc(goalId, date)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public MissionResponse updateStatus(UUID userId, UUID missionId, MissionStatus requestedStatus) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new IllegalArgumentException("Mission not found"));
        verifyGoalOwnership(userId, mission.getGoalId());

        if (requestedStatus == MissionStatus.COMPLETED || requestedStatus == MissionStatus.SUBMITTED) {
            throw new IllegalArgumentException("Mission completion must be verified through proof submission");
        }
        if (mission.getStatus() == MissionStatus.COMPLETED || mission.getStatus() == MissionStatus.SUBMITTED) {
            throw new IllegalArgumentException("Completed or submitted missions cannot be changed before review");
        }
        if (mission.getStatus() == MissionStatus.SKIPPED) {
            throw new IllegalArgumentException("Skipped missions cannot be restarted");
        }
        if (mission.getStatus() == MissionStatus.PENDING
                && requestedStatus != MissionStatus.IN_PROGRESS && requestedStatus != MissionStatus.SKIPPED) {
            throw new IllegalArgumentException("A pending mission can only be started or skipped");
        }
        if (mission.getStatus() == MissionStatus.IN_PROGRESS && requestedStatus != MissionStatus.SKIPPED) {
            throw new IllegalArgumentException("An in-progress mission can only be skipped; completion requires proof review");
        }

        mission.setStatus(requestedStatus);
        mission.setCompletedAt(null);
        mission.setUpdatedAt(OffsetDateTime.now());
        return toResponse(missionRepository.save(mission));
    }

    private ZoneId userZone(UUID userId) {
        return userProfileRepository.findById(userId)
                .map(profile -> {
                    try {
                        return ZoneId.of(profile.getTimezone());
                    } catch (DateTimeException | NullPointerException ignored) {
                        return ZoneOffset.UTC;
                    }
                })
                .orElse(ZoneOffset.UTC);
    }

    private void validateDates(LocalDate scheduledDate, LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(scheduledDate)) {
            throw new IllegalArgumentException("Due date cannot be before scheduled date");
        }
    }

    private void validateWeeklyTarget(UUID goalId, UUID weeklyTargetId) {
        if (weeklyTargetId == null) return;
        var weeklyTarget = weeklyTargetRepository.findById(weeklyTargetId)
                .orElseThrow(() -> new IllegalArgumentException("Weekly target not found"));
        var milestone = milestoneRepository.findById(weeklyTarget.getMilestoneId())
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found"));
        var roadmap = roadmapRepository.findById(milestone.getRoadmapId())
                .orElseThrow(() -> new IllegalArgumentException("Roadmap not found"));
        if (!roadmap.getGoalId().equals(goalId)) {
            throw new IllegalArgumentException("Weekly target does not belong to this goal");
        }
    }

    private void verifyGoalOwnership(UUID userId, UUID goalId) {
        goalRepository.findById(goalId)
                .filter(goal -> goal.getUserId().equals(userId))
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
    }

    private MissionResponse toResponse(Mission mission) {
        return new MissionResponse(
                mission.getId(), mission.getGoalId(), mission.getWeeklyTargetId(), mission.getRecurrenceSeriesId(),
                mission.getTitle(), mission.getDescription(), mission.getMissionType(),
                mission.getDifficulty(), mission.getEstimatedMinutes(), mission.getScheduledDate(),
                mission.getDueDate(), mission.getStatus(), mission.getXpReward(),
                mission.getCreatedAt(), mission.getUpdatedAt(), mission.getCompletedAt()
        );
    }
}

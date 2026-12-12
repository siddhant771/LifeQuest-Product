package com.lifequest.goal.service;

import com.lifequest.assessment.repository.GoalAssessmentRepository;
import com.lifequest.goal.dto.GoalRecommendationResponse;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.mission.entity.Mission;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.repository.MissionRepository;
import com.lifequest.user.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Deterministic planning fallback. Suggestions are advisory and do not mutate missions. */
@Service
public class GoalRecommendationService {
    private final GoalRepository goals;
    private final MissionRepository missions;
    private final GoalAssessmentRepository assessments;
    private final UserProfileRepository profiles;
    private final Clock clock;

    public GoalRecommendationService(GoalRepository goals, MissionRepository missions,
            GoalAssessmentRepository assessments, UserProfileRepository profiles, Clock clock) {
        this.goals = goals;
        this.missions = missions;
        this.assessments = assessments;
        this.profiles = profiles;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<GoalRecommendationResponse> getForGoal(UUID userId, UUID goalId) {
        goals.findById(goalId).filter(goal -> goal.getUserId().equals(userId))
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));

        LocalDate today = LocalDate.now(clock.withZone(userZone(userId)));
        List<Mission> all = missions.findByGoalIdOrderByScheduledDateAscCreatedAtAsc(goalId);
        List<Mission> overdue = all.stream()
                .filter(m -> (m.getStatus() == MissionStatus.PENDING || m.getStatus() == MissionStatus.IN_PROGRESS)
                        && (m.getDueDate() == null ? m.getScheduledDate() : m.getDueDate()).isBefore(today))
                .sorted(Comparator.comparing(Mission::getScheduledDate))
                .toList();

        List<GoalRecommendationResponse> advice = new ArrayList<>();
        if (!overdue.isEmpty()) {
            Mission oldest = overdue.getFirst();
            advice.add(new GoalRecommendationResponse(
                    "RESCHEDULE_OVERDUE", "Make room for a missed mission",
                    overdue.size() == 1
                            ? "This mission is past its planned date. Choose a realistic new day to continue."
                            : overdue.size() + " missions are past their planned dates. Move them across the week so the plan stays manageable.",
                    "RESCHEDULE", oldest.getId(), today.plusDays(1)));
        }

        var latest = assessments.findByGoalIdAndUserIdOrderByCreatedAtDesc(goalId, userId)
                .stream().findFirst();
        if (latest.isPresent()) {
            int weeklyMinutes = latest.get().getHoursPerWeek() * 60;
            long plannedMinutes = all.stream()
                    .filter(m -> m.getStatus() == MissionStatus.PENDING || m.getStatus() == MissionStatus.IN_PROGRESS)
                    .filter(m -> !m.getScheduledDate().isBefore(today)
                            && !m.getScheduledDate().isAfter(today.plusDays(6)))
                    .mapToLong(m -> m.getEstimatedMinutes() == null ? 0 : m.getEstimatedMinutes())
                    .sum();
            if (weeklyMinutes > 0 && plannedMinutes > weeklyMinutes) {
                advice.add(new GoalRecommendationResponse(
                        "REDUCE_WEEKLY_LOAD", "Keep this week realistic",
                        "Your upcoming missions add up to more time than the " + latest.get().getHoursPerWeek()
                                + " hours you said you have each week. Consider moving or shortening a mission.",
                        "REVIEW_WEEK", null, null));
            }
        }

        if (advice.isEmpty()) {
            advice.add(new GoalRecommendationResponse(
                    "KEEP_MOMENTUM", "Keep your next step small",
                    "Your plan has no overdue missions. Focus on the next scheduled task and review what you learn.",
                    "VIEW_MISSIONS", null, null));
        }
        return List.copyOf(advice);
    }

    private ZoneId userZone(UUID userId) {
        return profiles.findById(userId).map(profile -> {
            try {
                return ZoneId.of(profile.getTimezone());
            } catch (DateTimeException | NullPointerException ignored) {
                return ZoneOffset.UTC;
            }
        }).orElse(ZoneOffset.UTC);
    }
}


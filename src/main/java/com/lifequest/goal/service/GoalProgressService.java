package com.lifequest.goal.service;

import com.lifequest.goal.dto.GoalProgressResponse;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.mission.entity.Mission;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.repository.MissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GoalProgressService {

    private final GoalRepository goalRepository;
    private final MissionRepository missionRepository;

    public GoalProgressService(
            GoalRepository goalRepository,
            MissionRepository missionRepository
    ) {
        this.goalRepository = goalRepository;
        this.missionRepository = missionRepository;
    }

    @Transactional(readOnly = true)
    public GoalProgressResponse getProgress(UUID userId, UUID goalId) {
        goalRepository.findById(goalId)
                .filter(goal -> goal.getUserId().equals(userId))
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));

        List<Mission> missions = missionRepository
                .findByGoalIdOrderByScheduledDateAscCreatedAtAsc(goalId);

        long total = missions.size();
        long completed = count(missions, MissionStatus.COMPLETED);
        int percentage = total == 0 ? 0 : (int) Math.round(completed * 100.0 / total);

        return new GoalProgressResponse(
                total,
                completed,
                count(missions, MissionStatus.IN_PROGRESS),
                count(missions, MissionStatus.PENDING),
                count(missions, MissionStatus.SUBMITTED),
                count(missions, MissionStatus.SKIPPED),
                percentage
        );
    }

    private long count(List<Mission> missions, MissionStatus status) {
        return missions.stream().filter(mission -> mission.getStatus() == status).count();
    }
}

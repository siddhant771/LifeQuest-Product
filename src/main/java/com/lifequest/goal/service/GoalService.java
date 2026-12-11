
package com.lifequest.goal.service;

import com.lifequest.goal.dto.CreateGoalRequest;
import com.lifequest.goal.dto.GoalResponse;
import com.lifequest.goal.entity.Goal;
import com.lifequest.goal.entity.GoalStatus;
import com.lifequest.goal.repository.GoalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class GoalService {

    private final GoalRepository goalRepository;

    public GoalService(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    @Transactional
    public GoalResponse createGoal(
            UUID userId,
            CreateGoalRequest request
    ) {
        if (request.targetDate() != null &&
                request.targetDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "Target date cannot be before start date"
            );
        }

        if (goalRepository.existsByUserIdAndTitleIgnoreCase(
                userId, request.title().trim())) {
            throw new IllegalArgumentException(
                    "A goal with this title already exists"
            );
        }

        Goal goal = Goal.create(userId, request);

        return toResponse(goalRepository.save(goal));
    }

    @Transactional(readOnly = true)
    public GoalResponse getGoal(UUID userId, UUID goalId) {
        Goal goal = goalRepository.findById(goalId)
                .filter(g -> g.getUserId().equals(userId))
                .orElseThrow(() ->
                        new IllegalArgumentException("Goal not found"));

        return toResponse(goal);
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> getAllGoals(UUID userId) {
        return goalRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> getGoalsByStatus(
            UUID userId,
            GoalStatus status
    ) {
        return goalRepository.findByUserIdAndStatus(userId, status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public GoalResponse updateStatus(
            UUID userId,
            UUID goalId,
            GoalStatus status
    ) {
        Goal goal = goalRepository.findById(goalId)
                .filter(g -> g.getUserId().equals(userId))
                .orElseThrow(() ->
                        new IllegalArgumentException("Goal not found"));

        GoalStatus current = goal.getStatus();
        if (current == status) {
            return toResponse(goal);
        }

        boolean allowed = switch (current) {
            case ACTIVE -> status == GoalStatus.PAUSED
                    || status == GoalStatus.COMPLETED
                    || status == GoalStatus.ARCHIVED;
            case PAUSED -> status == GoalStatus.ACTIVE
                    || status == GoalStatus.ARCHIVED;
            case COMPLETED -> status == GoalStatus.ARCHIVED;
            case ARCHIVED -> false;
        };
        if (!allowed) {
            throw new IllegalArgumentException(
                    "Cannot change goal status from " + current + " to " + status
            );
        }

        goal.setStatus(status);
        goal.setUpdatedAt(OffsetDateTime.now());

        return toResponse(goalRepository.save(goal));
    }

    private GoalResponse toResponse(Goal goal) {
        return new GoalResponse(
                goal.getId(),
                goal.getUserId(),
                goal.getTitle(),
                goal.getDescription(),
                goal.getCategory(),
                goal.getCurrentLevel(),
                goal.getTargetOutcome(),
                goal.getStartDate(),
                goal.getTargetDate(),
                goal.getDailyMinutes(),
                goal.getStatus(),
                goal.getCreatedAt(),
                goal.getUpdatedAt()
        );
    }
}

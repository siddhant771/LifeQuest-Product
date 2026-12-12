package com.lifequest.goal.repository;

import com.lifequest.goal.entity.Goal;
import com.lifequest.goal.entity.GoalStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GoalRepository extends JpaRepository<Goal, UUID> {

    List<Goal> findByUserId(UUID userId);

    List<Goal> findByUserIdAndStatus(
            UUID userId,
            GoalStatus status
    );

    boolean existsByUserIdAndTitleIgnoreCase(
            UUID userId,
            String title
    );
}
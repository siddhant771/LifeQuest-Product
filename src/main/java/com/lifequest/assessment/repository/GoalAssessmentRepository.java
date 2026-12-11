package com.lifequest.assessment.repository;

import com.lifequest.assessment.entity.GoalAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface GoalAssessmentRepository extends JpaRepository<GoalAssessment, UUID> {
    List<GoalAssessment> findByGoalIdAndUserIdOrderByCreatedAtDesc(UUID goalId, UUID userId);
}
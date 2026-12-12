package com.lifequest.assessment.service;

import com.lifequest.assessment.dto.AssessmentRequest;
import com.lifequest.assessment.dto.AssessmentResponse;
import com.lifequest.assessment.entity.GoalAssessment;
import com.lifequest.assessment.repository.GoalAssessmentRepository;
import com.lifequest.goal.repository.GoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class GoalAssessmentService {
    private final GoalAssessmentRepository assessmentRepository;
    private final GoalRepository goalRepository;

    public GoalAssessmentService(GoalAssessmentRepository assessmentRepository, GoalRepository goalRepository) {
        this.assessmentRepository = assessmentRepository;
        this.goalRepository = goalRepository;
    }

    @Transactional
    public AssessmentResponse create(UUID userId, UUID goalId, AssessmentRequest request) {
        goalRepository.findById(goalId)
                .filter(goal -> goal.getUserId().equals(userId))
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        GoalAssessment assessment = GoalAssessment.create(
                goalId, userId, request.confidenceLevel(), request.hoursPerWeek(),
                request.experienceLevel(), request.baselineNotes(), request.targetDate());
        return toResponse(assessmentRepository.save(assessment));
    }

    @Transactional(readOnly = true)
    public List<AssessmentResponse> getHistory(UUID userId, UUID goalId) {
        goalRepository.findById(goalId)
                .filter(goal -> goal.getUserId().equals(userId))
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        return assessmentRepository.findByGoalIdAndUserIdOrderByCreatedAtDesc(goalId, userId)
                .stream().map(this::toResponse).toList();
    }

    private AssessmentResponse toResponse(GoalAssessment a) {
        String load = a.getHoursPerWeek() <= 3 ? "Light: 1–3 hours/week"
                : a.getHoursPerWeek() <= 7 ? "Steady: 4–7 hours/week"
                : a.getHoursPerWeek() <= 14 ? "Focused: 8–14 hours/week"
                : "Intensive: 15+ hours/week";
        return new AssessmentResponse(a.getId(), a.getGoalId(), a.getConfidenceLevel(),
                a.getHoursPerWeek(), a.getExperienceLevel(), a.getBaselineNotes(),
                a.getTargetDate(), a.getCreatedAt(), load);
    }
}
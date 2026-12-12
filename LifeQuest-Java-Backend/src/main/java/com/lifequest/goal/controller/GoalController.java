package com.lifequest.goal.controller;

import com.lifequest.goal.dto.CreateGoalRequest;
import com.lifequest.goal.dto.GoalProgressResponse;
import com.lifequest.goal.dto.GoalRecommendationResponse;
import com.lifequest.goal.dto.GoalResponse;
import com.lifequest.goal.entity.GoalStatus;
import com.lifequest.goal.service.GoalProgressService;
import com.lifequest.goal.service.GoalRecommendationService;
import com.lifequest.goal.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/goals")
public class GoalController {
    private final GoalService goalService;
    private final GoalProgressService goalProgressService;
    private final GoalRecommendationService recommendationService;

    public GoalController(
            GoalService goalService,
            GoalProgressService goalProgressService,
            GoalRecommendationService recommendationService
    ) {
        this.goalService = goalService;
        this.goalProgressService = goalProgressService;
        this.recommendationService = recommendationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GoalResponse createGoal(@AuthenticationPrincipal Jwt jwt,
                                   @Valid @RequestBody CreateGoalRequest request) {
        return goalService.createGoal(userId(jwt), request);
    }

    @GetMapping
    public List<GoalResponse> getAllGoals(@AuthenticationPrincipal Jwt jwt) {
        return goalService.getAllGoals(userId(jwt));
    }

    @GetMapping("/{goalId}")
    public GoalResponse getGoal(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID goalId) {
        return goalService.getGoal(userId(jwt), goalId);
    }

    @GetMapping("/{goalId}/progress")
    public GoalProgressResponse getProgress(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID goalId
    ) {
        return goalProgressService.getProgress(userId(jwt), goalId);
    }

    @GetMapping("/{goalId}/recommendations")
    public List<GoalRecommendationResponse> getRecommendations(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID goalId
    ) {
        return recommendationService.getForGoal(userId(jwt), goalId);
    }

    @GetMapping("/status/{status}")
    public List<GoalResponse> getGoalsByStatus(@AuthenticationPrincipal Jwt jwt,
                                               @PathVariable GoalStatus status) {
        return goalService.getGoalsByStatus(userId(jwt), status);
    }

    @PatchMapping("/{goalId}/status")
    public GoalResponse updateStatus(@AuthenticationPrincipal Jwt jwt,
                                     @PathVariable UUID goalId,
                                     @RequestParam GoalStatus status) {
        return goalService.updateStatus(userId(jwt), goalId, status);
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}



package com.lifequest.goal.controller;

import com.lifequest.goal.dto.CreateGoalRequest;
import com.lifequest.goal.dto.GoalResponse;
import com.lifequest.goal.entity.GoalStatus;
import com.lifequest.goal.service.GoalService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    // Temporary testing approach.
    // Replace with authenticated user ID later.
    private UUID getTestUserId() {
        return UUID.fromString(
                "REPLACE-WITH-REGISTERED-USER-UUID"
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GoalResponse createGoal(
            @Valid @RequestBody CreateGoalRequest request
    ) {
        return goalService.createGoal(getTestUserId(), request);
    }

    @GetMapping
    public List<GoalResponse> getAllGoals() {
        return goalService.getAllGoals(getTestUserId());
    }

    @GetMapping("/{goalId}")
    public GoalResponse getGoal(@PathVariable UUID goalId) {
        return goalService.getGoal(getTestUserId(), goalId);
    }

    @GetMapping("/status/{status}")
    public List<GoalResponse> getGoalsByStatus(
            @PathVariable GoalStatus status
    ) {
        return goalService.getGoalsByStatus(
                getTestUserId(), status
        );
    }

    @PatchMapping("/{goalId}/status")
    public GoalResponse updateStatus(
            @PathVariable UUID goalId,
            @RequestParam GoalStatus status
    ) {
        return goalService.updateStatus(
                getTestUserId(), goalId, status
        );
    }
}

package com.lifequest.assessment.controller;

import com.lifequest.assessment.dto.AssessmentRequest;
import com.lifequest.assessment.dto.AssessmentResponse;
import com.lifequest.assessment.service.GoalAssessmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/goals/{goalId}/assessments")
public class GoalAssessmentController {
    private final GoalAssessmentService service;
    public GoalAssessmentController(GoalAssessmentService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentResponse create(@AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID goalId, @Valid @RequestBody AssessmentRequest request) {
        return service.create(UUID.fromString(jwt.getSubject()), goalId, request);
    }

    @GetMapping
    public List<AssessmentResponse> history(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID goalId) {
        return service.getHistory(UUID.fromString(jwt.getSubject()), goalId);
    }
}
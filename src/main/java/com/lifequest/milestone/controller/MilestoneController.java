package com.lifequest.milestone.controller;

import com.lifequest.milestone.dto.CreateMilestoneRequest;
import com.lifequest.milestone.dto.MilestoneResponse;
import com.lifequest.milestone.service.MilestoneService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/milestones")
public class MilestoneController {
    private final MilestoneService service;

    public MilestoneController(MilestoneService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MilestoneResponse create(@AuthenticationPrincipal Jwt jwt,
                                    @Valid @RequestBody CreateMilestoneRequest request) {
        return service.create(userId(jwt), request);
    }

    @GetMapping("/roadmap/{roadmapId}")
    public List<MilestoneResponse> getByRoadmap(@AuthenticationPrincipal Jwt jwt,
                                                @PathVariable UUID roadmapId) {
        return service.getByRoadmap(userId(jwt), roadmapId);
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
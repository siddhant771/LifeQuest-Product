package com.lifequest.roadmap.controller;

import com.lifequest.roadmap.dto.CreateRoadmapRequest;
import com.lifequest.roadmap.dto.RoadmapResponse;
import com.lifequest.roadmap.service.RoadmapGenerationService;
import com.lifequest.roadmap.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/roadmaps")
public class RoadmapController {
    private final RoadmapService service;
    private final RoadmapGenerationService generationService;

    public RoadmapController(RoadmapService service, RoadmapGenerationService generationService) {
        this.service = service;
        this.generationService = generationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoadmapResponse create(@AuthenticationPrincipal Jwt jwt,
                                  @Valid @RequestBody CreateRoadmapRequest request) {
        return service.create(userId(jwt), request);
    }

    @PostMapping("/generate/{goalId}")
    @ResponseStatus(HttpStatus.CREATED)
    public List<RoadmapResponse> generate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID goalId) {
        generationService.generate(userId(jwt), goalId);
        return service.getByGoal(userId(jwt), goalId);
    }

    @GetMapping("/goal/{goalId}")
    public List<RoadmapResponse> getByGoal(@AuthenticationPrincipal Jwt jwt,
                                           @PathVariable UUID goalId) {
        return service.getByGoal(userId(jwt), goalId);
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}

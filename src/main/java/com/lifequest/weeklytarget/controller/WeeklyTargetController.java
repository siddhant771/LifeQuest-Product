package com.lifequest.weeklytarget.controller;

import com.lifequest.weeklytarget.dto.CreateWeeklyTargetRequest;
import com.lifequest.weeklytarget.dto.WeeklyTargetResponse;
import com.lifequest.weeklytarget.service.WeeklyTargetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/weekly-targets")
public class WeeklyTargetController {
    private final WeeklyTargetService service;

    public WeeklyTargetController(WeeklyTargetService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WeeklyTargetResponse create(@AuthenticationPrincipal Jwt jwt,
                                       @Valid @RequestBody CreateWeeklyTargetRequest request) {
        return service.create(userId(jwt), request);
    }

    @GetMapping("/milestone/{milestoneId}")
    public List<WeeklyTargetResponse> getByMilestone(@AuthenticationPrincipal Jwt jwt,
                                                     @PathVariable UUID milestoneId) {
        return service.getByMilestone(userId(jwt), milestoneId);
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
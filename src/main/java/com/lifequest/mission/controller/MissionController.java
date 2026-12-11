package com.lifequest.mission.controller;

import com.lifequest.mission.dto.CreateMissionRequest;
import com.lifequest.mission.dto.CreateMissionSeriesRequest;
import com.lifequest.mission.dto.MissionResponse;
import com.lifequest.mission.dto.UpdateMissionRequest;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.service.MissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/missions")
public class MissionController {

    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MissionResponse create(@AuthenticationPrincipal Jwt jwt,
                                  @Valid @RequestBody CreateMissionRequest request) {
        return missionService.create(userId(jwt), request);
    }

    @PostMapping("/series")
    @ResponseStatus(HttpStatus.CREATED)
    public List<MissionResponse> createSeries(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateMissionSeriesRequest request) {
        return missionService.createSeries(userId(jwt), request);
    }

    @GetMapping("/series/{seriesId}")
    public List<MissionResponse> getSeries(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID seriesId) {
        return missionService.getSeries(userId(jwt), seriesId);
    }

    @DeleteMapping("/series/{seriesId}/future")
    public int cancelFutureSeriesOccurrences(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID seriesId) {
        return missionService.cancelFutureSeriesOccurrences(userId(jwt), seriesId);
    }

    @PutMapping("/{missionId}")
    public MissionResponse update(@AuthenticationPrincipal Jwt jwt,
                                  @PathVariable UUID missionId,
                                  @Valid @RequestBody UpdateMissionRequest request) {
        return missionService.update(userId(jwt), missionId, request);
    }

    @GetMapping("/goal/{goalId}")
    public List<MissionResponse> getByGoal(@AuthenticationPrincipal Jwt jwt,
                                           @PathVariable UUID goalId) {
        return missionService.getByGoal(userId(jwt), goalId);
    }

    @GetMapping("/goal/{goalId}/date/{date}")
    public List<MissionResponse> getByDate(@AuthenticationPrincipal Jwt jwt,
                                           @PathVariable UUID goalId,
                                           @PathVariable LocalDate date) {
        return missionService.getByDate(userId(jwt), goalId, date);
    }

    @PatchMapping("/{missionId}/status")
    public MissionResponse updateStatus(@AuthenticationPrincipal Jwt jwt,
                                        @PathVariable UUID missionId,
                                        @RequestParam MissionStatus status) {
        return missionService.updateStatus(userId(jwt), missionId, status);
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
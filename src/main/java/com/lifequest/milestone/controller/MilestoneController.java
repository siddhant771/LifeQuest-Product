package com.lifequest.milestone.controller;
import com.lifequest.milestone.dto.*;
import com.lifequest.milestone.service.MilestoneService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/milestones")
public class MilestoneController{
 private final MilestoneService service;public MilestoneController(MilestoneService service){this.service=service;}
 // Temporary development identity; replace with JWT principal in the authentication task.
 private UUID currentUserId(){return UUID.fromString("REPLACE-WITH-REGISTERED-USER-UUID");}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public MilestoneResponse create(@Valid @RequestBody CreateMilestoneRequest req){return service.create(currentUserId(),req);}
 @GetMapping("/roadmap/{roadmapId}") public List<MilestoneResponse> getByRoadmap(@PathVariable UUID roadmapId){return service.getByRoadmap(currentUserId(),roadmapId);}
}
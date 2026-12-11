package com.lifequest.roadmap.controller;
import com.lifequest.roadmap.dto.*;
import com.lifequest.roadmap.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/roadmaps")
public class RoadmapController{
 private final RoadmapService service; public RoadmapController(RoadmapService service){this.service=service;}
 // Temporary development identity; replace with JWT principal in the authentication task.
 private UUID currentUserId(){return UUID.fromString("REPLACE-WITH-REGISTERED-USER-UUID");}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public RoadmapResponse create(@Valid @RequestBody CreateRoadmapRequest req){return service.create(currentUserId(),req);}
 @GetMapping("/goal/{goalId}") public List<RoadmapResponse> getByGoal(@PathVariable UUID goalId){return service.getByGoal(currentUserId(),goalId);}
}
package com.lifequest.weeklytarget.controller;
import com.lifequest.weeklytarget.dto.*;
import com.lifequest.weeklytarget.service.WeeklyTargetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/weekly-targets")
public class WeeklyTargetController{
 private final WeeklyTargetService service;public WeeklyTargetController(WeeklyTargetService service){this.service=service;}
 // Temporary development identity; replace with JWT principal in the authentication task.
 private UUID currentUserId(){return UUID.fromString("REPLACE-WITH-REGISTERED-USER-UUID");}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public WeeklyTargetResponse create(@Valid @RequestBody CreateWeeklyTargetRequest req){return service.create(currentUserId(),req);}
 @GetMapping("/milestone/{milestoneId}") public List<WeeklyTargetResponse> getByMilestone(@PathVariable UUID milestoneId){return service.getByMilestone(currentUserId(),milestoneId);}
}
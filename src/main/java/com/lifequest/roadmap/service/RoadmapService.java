package com.lifequest.roadmap.service;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.roadmap.dto.*;
import com.lifequest.roadmap.entity.Roadmap;
import com.lifequest.roadmap.repository.RoadmapRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class RoadmapService{
 private final RoadmapRepository roadmaps; private final GoalRepository goals;
 public RoadmapService(RoadmapRepository roadmaps,GoalRepository goals){this.roadmaps=roadmaps;this.goals=goals;}
 @Transactional public RoadmapResponse create(UUID userId,CreateRoadmapRequest req){
  var goal=goals.findById(req.goalId()).filter(g->g.getUserId().equals(userId)).orElseThrow(()->new IllegalArgumentException("Goal not found"));
  if(req.targetDate()!=null&&req.targetDate().isBefore(req.startDate())) throw new IllegalArgumentException("Target date cannot be before start date");
  int version=roadmaps.findTopByGoalIdOrderByVersionDesc(goal.getId()).map(r->r.getVersion()+1).orElse(1);
  return response(roadmaps.save(Roadmap.create(goal.getId(),req.title(),req.description(),version,req.startDate(),req.targetDate())));
 }
 @Transactional(readOnly=true) public List<RoadmapResponse> getByGoal(UUID userId,UUID goalId){
  goals.findById(goalId).filter(g->g.getUserId().equals(userId)).orElseThrow(()->new IllegalArgumentException("Goal not found"));
  return roadmaps.findByGoalIdOrderByVersionDesc(goalId).stream().map(this::response).toList();
 }
 private RoadmapResponse response(Roadmap r){return new RoadmapResponse(r.getId(),r.getGoalId(),r.getTitle(),r.getDescription(),r.getVersion(),r.getStatus(),r.getStartDate(),r.getTargetDate(),r.getCreatedAt(),r.getUpdatedAt());}
}
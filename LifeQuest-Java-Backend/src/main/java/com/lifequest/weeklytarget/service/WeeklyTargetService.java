package com.lifequest.weeklytarget.service;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.milestone.repository.MilestoneRepository;
import com.lifequest.roadmap.repository.RoadmapRepository;
import com.lifequest.weeklytarget.dto.*;
import com.lifequest.weeklytarget.entity.WeeklyTarget;
import com.lifequest.weeklytarget.repository.WeeklyTargetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class WeeklyTargetService{
 private final WeeklyTargetRepository targets;private final MilestoneRepository milestones;private final RoadmapRepository roadmaps;private final GoalRepository goals;
 public WeeklyTargetService(WeeklyTargetRepository targets,MilestoneRepository milestones,RoadmapRepository roadmaps,GoalRepository goals){this.targets=targets;this.milestones=milestones;this.roadmaps=roadmaps;this.goals=goals;}
 @Transactional public WeeklyTargetResponse create(UUID userId,CreateWeeklyTargetRequest req){
  var milestone=milestones.findById(req.milestoneId()).orElseThrow(()->new IllegalArgumentException("Milestone not found"));
  var roadmap=roadmaps.findById(milestone.getRoadmapId()).orElseThrow(()->new IllegalArgumentException("Milestone not found"));
  goals.findById(roadmap.getGoalId()).filter(g->g.getUserId().equals(userId)).orElseThrow(()->new IllegalArgumentException("Milestone not found"));
  if(req.endDate().isBefore(req.startDate()))throw new IllegalArgumentException("End date cannot be before start date");
  if(targets.existsByMilestoneIdAndWeekNumber(milestone.getId(),req.weekNumber()))throw new IllegalArgumentException("Week number already exists in this milestone");
  return response(targets.save(WeeklyTarget.create(milestone.getId(),req.title(),req.description(),req.weekNumber(),req.startDate(),req.endDate())));
 }
 @Transactional(readOnly=true) public List<WeeklyTargetResponse> getByMilestone(UUID userId,UUID milestoneId){
  var milestone=milestones.findById(milestoneId).orElseThrow(()->new IllegalArgumentException("Milestone not found"));
  var roadmap=roadmaps.findById(milestone.getRoadmapId()).orElseThrow(()->new IllegalArgumentException("Milestone not found"));
  goals.findById(roadmap.getGoalId()).filter(g->g.getUserId().equals(userId)).orElseThrow(()->new IllegalArgumentException("Milestone not found"));
  return targets.findByMilestoneIdOrderByWeekNumberAsc(milestoneId).stream().map(this::response).toList();
 }
 private WeeklyTargetResponse response(WeeklyTarget w){return new WeeklyTargetResponse(w.getId(),w.getMilestoneId(),w.getTitle(),w.getDescription(),w.getWeekNumber(),w.getStartDate(),w.getEndDate(),w.getStatus(),w.getCreatedAt(),w.getUpdatedAt());}
}
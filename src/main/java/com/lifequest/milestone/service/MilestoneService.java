package com.lifequest.milestone.service;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.milestone.dto.*;
import com.lifequest.milestone.entity.Milestone;
import com.lifequest.milestone.repository.MilestoneRepository;
import com.lifequest.roadmap.repository.RoadmapRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class MilestoneService{
 private final MilestoneRepository milestones;private final RoadmapRepository roadmaps;private final GoalRepository goals;
 public MilestoneService(MilestoneRepository milestones,RoadmapRepository roadmaps,GoalRepository goals){this.milestones=milestones;this.roadmaps=roadmaps;this.goals=goals;}
 @Transactional public MilestoneResponse create(UUID userId,CreateMilestoneRequest req){
  var roadmap=roadmaps.findById(req.roadmapId()).orElseThrow(()->new IllegalArgumentException("Roadmap not found"));
  goals.findById(roadmap.getGoalId()).filter(g->g.getUserId().equals(userId)).orElseThrow(()->new IllegalArgumentException("Roadmap not found"));
  if(req.targetDate()!=null&&req.targetDate().isBefore(req.startDate()))throw new IllegalArgumentException("Target date cannot be before start date");
  if(milestones.existsByRoadmapIdAndSequenceNumber(roadmap.getId(),req.sequenceNumber()))throw new IllegalArgumentException("Sequence number already exists");
  return response(milestones.save(Milestone.create(roadmap.getId(),req.title(),req.description(),req.sequenceNumber(),req.startDate(),req.targetDate())));
 }
 @Transactional(readOnly=true) public List<MilestoneResponse> getByRoadmap(UUID userId,UUID roadmapId){
  var roadmap=roadmaps.findById(roadmapId).orElseThrow(()->new IllegalArgumentException("Roadmap not found"));
  goals.findById(roadmap.getGoalId()).filter(g->g.getUserId().equals(userId)).orElseThrow(()->new IllegalArgumentException("Roadmap not found"));
  return milestones.findByRoadmapIdOrderBySequenceNumberAsc(roadmapId).stream().map(this::response).toList();
 }
 private MilestoneResponse response(Milestone m){return new MilestoneResponse(m.getId(),m.getRoadmapId(),m.getTitle(),m.getDescription(),m.getSequenceNumber(),m.getStartDate(),m.getTargetDate(),m.getStatus(),m.getCreatedAt(),m.getUpdatedAt());}
}
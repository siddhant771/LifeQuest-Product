package com.lifequest.milestone.repository;
import com.lifequest.milestone.entity.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface MilestoneRepository extends JpaRepository<Milestone,UUID>{
 List<Milestone> findByRoadmapIdOrderBySequenceNumberAsc(UUID roadmapId);
 boolean existsByRoadmapIdAndSequenceNumber(UUID roadmapId,Integer sequenceNumber);
}
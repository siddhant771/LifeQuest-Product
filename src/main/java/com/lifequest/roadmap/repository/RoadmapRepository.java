package com.lifequest.roadmap.repository;
import com.lifequest.roadmap.entity.Roadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface RoadmapRepository extends JpaRepository<Roadmap,UUID>{
 List<Roadmap> findByGoalIdOrderByVersionDesc(UUID goalId);
 Optional<Roadmap> findTopByGoalIdOrderByVersionDesc(UUID goalId);
}
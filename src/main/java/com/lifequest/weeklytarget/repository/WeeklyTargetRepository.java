package com.lifequest.weeklytarget.repository;
import com.lifequest.weeklytarget.entity.WeeklyTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface WeeklyTargetRepository extends JpaRepository<WeeklyTarget,UUID>{
 List<WeeklyTarget> findByMilestoneIdOrderByWeekNumberAsc(UUID milestoneId);
 boolean existsByMilestoneIdAndWeekNumber(UUID milestoneId,Integer weekNumber);
}
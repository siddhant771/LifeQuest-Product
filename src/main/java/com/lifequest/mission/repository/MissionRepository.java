package com.lifequest.mission.repository;

import com.lifequest.mission.entity.Mission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MissionRepository extends JpaRepository<Mission, UUID> {
    List<Mission> findByGoalIdOrderByScheduledDateAscCreatedAtAsc(UUID goalId);
    List<Mission> findByGoalIdAndScheduledDateOrderByCreatedAtAsc(UUID goalId, LocalDate scheduledDate);
    Optional<Mission> findByIdAndGoalId(UUID id, UUID goalId);
    List<Mission> findByRecurrenceSeriesIdOrderByScheduledDateAsc(UUID recurrenceSeriesId);
}

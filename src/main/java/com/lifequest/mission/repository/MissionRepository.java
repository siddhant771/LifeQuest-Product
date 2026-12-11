package com.lifequest.mission.repository;

import com.lifequest.mission.entity.Mission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MissionRepository extends JpaRepository<Mission, UUID> {
    List<Mission> findByGoalIdOrderByScheduledDateAscCreatedAtAsc(UUID goalId);
    List<Mission> findByGoalIdAndScheduledDateOrderByCreatedAtAsc(UUID goalId, LocalDate scheduledDate);
    Optional<Mission> findByIdAndGoalId(UUID id, UUID goalId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Mission m where m.id = :id")
    Optional<Mission> findByIdForUpdate(@Param("id") UUID id);
    List<Mission> findByRecurrenceSeriesIdOrderByScheduledDateAsc(UUID recurrenceSeriesId);
}

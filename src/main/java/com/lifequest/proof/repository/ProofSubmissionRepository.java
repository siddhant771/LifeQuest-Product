package com.lifequest.proof.repository;

import com.lifequest.proof.entity.ProofSubmission;
import com.lifequest.proof.entity.ProofStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProofSubmissionRepository extends JpaRepository<ProofSubmission, UUID> {
    List<ProofSubmission> findByMissionIdAndUserIdOrderBySubmittedAtDesc(UUID missionId, UUID userId);
    Optional<ProofSubmission> findFirstByMissionIdAndStatus(UUID missionId, ProofStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ProofSubmission p where p.id = :id")
    Optional<ProofSubmission> findByIdForUpdate(@Param("id") UUID id);
}

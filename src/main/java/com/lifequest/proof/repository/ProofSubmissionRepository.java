package com.lifequest.proof.repository;

import com.lifequest.proof.entity.ProofSubmission;
import com.lifequest.proof.entity.ProofStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProofSubmissionRepository extends JpaRepository<ProofSubmission, UUID> {
    List<ProofSubmission> findByMissionIdAndUserIdOrderBySubmittedAtDesc(UUID missionId, UUID userId);
    Optional<ProofSubmission> findFirstByMissionIdAndStatus(UUID missionId, ProofStatus status);
}

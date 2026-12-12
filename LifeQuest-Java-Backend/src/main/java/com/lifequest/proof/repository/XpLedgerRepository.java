package com.lifequest.proof.repository;

import com.lifequest.proof.entity.XpLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface XpLedgerRepository extends JpaRepository<XpLedgerEntry, UUID> {
    List<XpLedgerEntry> findByUserIdOrderByAwardedAtDesc(UUID userId);
    boolean existsByMissionId(UUID missionId);
}

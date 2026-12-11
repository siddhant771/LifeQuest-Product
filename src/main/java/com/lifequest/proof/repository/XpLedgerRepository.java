package com.lifequest.proof.repository;

import com.lifequest.proof.entity.XpLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.UUID;

public interface XpLedgerRepository extends JpaRepository<XpLedgerEntry, UUID> {
    int sumPointsByUserId(UUID userId);
    long countByUserId(UUID userId);

    @Query("select count(distinct cast(x.awardedAt as LocalDate)) from XpLedgerEntry x where x.userId = :userId and x.awardedAt >= :from")
    long countActiveDaysSince(@Param("userId") UUID userId, @Param("from") java.time.OffsetDateTime from);

    @Query("select count(x) from XpLedgerEntry x where x.userId = :userId and x.awardedAt >= :start and x.awardedAt < :end")
    long countAwardsBetween(@Param("userId") UUID userId, @Param("start") java.time.OffsetDateTime start, @Param("end") java.time.OffsetDateTime end);
}

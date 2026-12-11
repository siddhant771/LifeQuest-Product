package com.lifequest.proof.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "xp_ledger")
public class XpLedgerEntry {
    @Id
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "mission_id", nullable = false, unique = true)
    private UUID missionId;
    @Column(name = "proof_id", nullable = false, unique = true)
    private UUID proofId;
    @Column(nullable = false)
    private Integer points;
    @Column(nullable = false, length = 200)
    private String reason;
    @Column(name = "awarded_at", nullable = false)
    private OffsetDateTime awardedAt;

    protected XpLedgerEntry() {}

    public static XpLedgerEntry award(UUID userId, UUID missionId, UUID proofId, int points, String reason) {
        XpLedgerEntry entry = new XpLedgerEntry();
        entry.id = UUID.randomUUID();
        entry.userId = userId;
        entry.missionId = missionId;
        entry.proofId = proofId;
        entry.points = points;
        entry.reason = reason;
        entry.awardedAt = OffsetDateTime.now();
        return entry;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getMissionId() { return missionId; }
    public UUID getProofId() { return proofId; }
    public Integer getPoints() { return points; }
    public String getReason() { return reason; }
    public OffsetDateTime getAwardedAt() { return awardedAt; }
}

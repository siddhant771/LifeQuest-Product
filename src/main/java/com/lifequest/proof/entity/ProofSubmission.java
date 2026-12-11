package com.lifequest.proof.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "proof_submissions")
public class ProofSubmission {
    @Id
    private UUID id;
    @Column(name = "mission_id", nullable = false)
    private UUID missionId;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Enumerated(EnumType.STRING)
    @Column(name = "evidence_type", nullable = false, length = 20)
    private EvidenceType evidenceType;
    @Column(name = "evidence_content", nullable = false, columnDefinition = "TEXT")
    private String evidenceContent;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProofStatus status;
    @Column(name = "review_note", length = 1000)
    private String reviewNote;
    @Column(name = "submitted_at", nullable = false)
    private OffsetDateTime submittedAt;
    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;

    protected ProofSubmission() {}

    public static ProofSubmission submit(UUID missionId, UUID userId, EvidenceType type, String content) {
        ProofSubmission proof = new ProofSubmission();
        proof.id = UUID.randomUUID();
        proof.missionId = missionId;
        proof.userId = userId;
        proof.evidenceType = type;
        proof.evidenceContent = content.trim();
        proof.status = ProofStatus.PENDING;
        proof.submittedAt = OffsetDateTime.now();
        return proof;
    }

    public void review(boolean approved, String note) {
        this.status = approved ? ProofStatus.APPROVED : ProofStatus.REJECTED;
        this.reviewNote = note;
        this.reviewedAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public UUID getMissionId() { return missionId; }
    public UUID getUserId() { return userId; }
    public EvidenceType getEvidenceType() { return evidenceType; }
    public String getEvidenceContent() { return evidenceContent; }
    public ProofStatus getStatus() { return status; }
    public String getReviewNote() { return reviewNote; }
    public OffsetDateTime getSubmittedAt() { return submittedAt; }
    public OffsetDateTime getReviewedAt() { return reviewedAt; }
}

package com.lifequest.proof.dto;

import com.lifequest.proof.entity.EvidenceType;
import com.lifequest.proof.entity.ProofStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ProofResponse(
        UUID id,
        UUID missionId,
        EvidenceType evidenceType,
        String evidenceContent,
        ProofStatus status,
        String reviewNote,
        OffsetDateTime submittedAt,
        OffsetDateTime reviewedAt
) {}

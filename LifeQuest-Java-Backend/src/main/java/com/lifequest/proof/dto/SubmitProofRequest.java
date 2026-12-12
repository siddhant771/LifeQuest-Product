package com.lifequest.proof.dto;

import com.lifequest.proof.entity.EvidenceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitProofRequest(
        @NotNull EvidenceType evidenceType,
        @NotBlank @Size(min = 10, max = 5000) String evidenceContent
) {}

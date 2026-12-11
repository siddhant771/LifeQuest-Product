package com.lifequest.proof.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewProofRequest(
        @NotNull Boolean approved,
        @Size(max = 1000) String reviewNote
) {}

package com.lifequest.proof.controller;

import com.lifequest.proof.dto.*;
import com.lifequest.proof.service.ProofService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
public class ProofController {
    private final ProofService proofService;

    public ProofController(ProofService proofService) {
        this.proofService = proofService;
    }

    @PostMapping("/api/v1/missions/{missionId}/proofs")
    @ResponseStatus(HttpStatus.CREATED)
    public ProofResponse submit(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID missionId,
                                @Valid @RequestBody SubmitProofRequest request) {
        return proofService.submit(UUID.fromString(jwt.getSubject()), missionId, request);
    }

    @GetMapping("/api/v1/missions/{missionId}/proofs")
    public List<ProofResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID missionId) {
        return proofService.list(UUID.fromString(jwt.getSubject()), missionId);
    }

    @PostMapping("/api/v1/proofs/{proofId}/review")
    public ProofResponse review(@PathVariable UUID proofId, @Valid @RequestBody ReviewProofRequest request,
                                @RequestHeader(value = "X-LifeQuest-Review-Key", required = false) String reviewKey) {
        return proofService.review(proofId, request, reviewKey);
    }

    @GetMapping("/api/v1/progress/summary")
    public ProgressSummaryResponse progress(@AuthenticationPrincipal Jwt jwt) {
        return proofService.progress(UUID.fromString(jwt.getSubject()));
    }
}

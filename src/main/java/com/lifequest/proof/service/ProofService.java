package com.lifequest.proof.service;

import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.achievement.service.AchievementService;
import com.lifequest.mission.entity.Mission;
import com.lifequest.mission.entity.MissionStatus;
import com.lifequest.mission.repository.MissionRepository;
import com.lifequest.proof.dto.*;
import com.lifequest.proof.entity.*;
import com.lifequest.proof.repository.ProofSubmissionRepository;
import com.lifequest.proof.repository.XpLedgerRepository;
import com.lifequest.user.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZoneId;
import java.time.DateTimeException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
public class ProofService {
    private final ProofSubmissionRepository proofRepository;
    private final XpLedgerRepository xpRepository;
    private final MissionRepository missionRepository;
    private final GoalRepository goalRepository;
    private final UserProfileRepository userProfileRepository;
    private final String reviewKey;
    private final AchievementService achievementService;

    public ProofService(ProofSubmissionRepository proofRepository, XpLedgerRepository xpRepository,
                        MissionRepository missionRepository, GoalRepository goalRepository,
                        UserProfileRepository userProfileRepository,
                        @Value("${lifequest.review.key:}") String reviewKey,
                        AchievementService achievementService) {
        this.proofRepository = proofRepository;
        this.xpRepository = xpRepository;
        this.missionRepository = missionRepository;
        this.goalRepository = goalRepository;
        this.userProfileRepository = userProfileRepository;
        this.reviewKey = reviewKey;
        this.achievementService = achievementService;
    }

    @Transactional
    public ProofResponse submit(UUID userId, UUID missionId, SubmitProofRequest request) {
        // Serialize submissions for this mission so concurrent requests cannot both pass the pending-proof check.
        Mission mission = missionRepository.findByIdForUpdate(missionId)
                .orElseThrow(() -> new IllegalArgumentException("Mission not found"));
        goalRepository.findById(mission.getGoalId())
                .filter(goal -> goal.getUserId().equals(userId))
                .orElseThrow(() -> new IllegalArgumentException("Mission not found"));
        if (mission.getStatus() != MissionStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Start the mission before submitting proof");
        }
        if (proofRepository.findFirstByMissionIdAndStatus(missionId, ProofStatus.PENDING).isPresent()) {
            throw new IllegalArgumentException("A proof is already awaiting review");
        }
        String content = request.evidenceContent().trim();
        if (request.evidenceType() == EvidenceType.URL) {
            try {
                URI uri = URI.create(content);
                if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                        || uri.getHost() == null) {
                    throw new IllegalArgumentException("Evidence URL must be a valid http or https link");
                }
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Evidence URL must be a valid http or https link");
            }
        }
        ProofSubmission proof = proofRepository.save(
                ProofSubmission.submit(missionId, userId, request.evidenceType(), content));
        mission.setStatus(MissionStatus.SUBMITTED);
        mission.setUpdatedAt(OffsetDateTime.now());
        missionRepository.save(mission);
        return response(proof);
    }

    @Transactional(readOnly = true)
    public List<ProofResponse> list(UUID userId, UUID missionId) {
        ownedMission(userId, missionId);
        return proofRepository.findByMissionIdAndUserIdOrderBySubmittedAtDesc(missionId, userId)
                .stream().map(this::response).toList();
    }

    @Transactional
    public ProofResponse review(UUID proofId, ReviewProofRequest request, String suppliedKey) {
        verifyReviewKey(suppliedKey);
        // Serialize reviews for the same proof so concurrent approvals cannot award XP twice.
        ProofSubmission proof = proofRepository.findByIdForUpdate(proofId)
                .orElseThrow(() -> new IllegalArgumentException("Proof not found"));
        if (proof.getStatus() != ProofStatus.PENDING) {
            throw new IllegalArgumentException("This proof has already been reviewed");
        }
        Mission mission = missionRepository.findById(proof.getMissionId())
                .orElseThrow(() -> new IllegalArgumentException("Mission not found"));
        boolean approved = request.approved();
        proof.review(approved, request.reviewNote() == null ? null : request.reviewNote().trim());
        if (approved) {
            mission.setStatus(MissionStatus.COMPLETED);
            mission.setCompletedAt(OffsetDateTime.now());
            xpRepository.saveAndFlush(XpLedgerEntry.award(proof.getUserId(), mission.getId(), proof.getId(),
                    mission.getXpReward(), "Verified mission: " + mission.getTitle()));
            achievementService.evaluate(proof.getUserId());
        } else {
            mission.setStatus(MissionStatus.IN_PROGRESS);
            mission.setCompletedAt(null);
        }
        mission.setUpdatedAt(OffsetDateTime.now());
        missionRepository.save(mission);
        return response(proofRepository.save(proof));
    }

    @Transactional(readOnly = true)
    public ProgressSummaryResponse progress(UUID userId) {
        List<XpLedgerEntry> entries = xpRepository.findByUserIdOrderByAwardedAtDesc(userId);
        int total = entries.stream().mapToInt(XpLedgerEntry::getPoints).sum();
        int level = (total / 100) + 1;
        int into = total % 100;
        ZoneId userZone = userZone(userId);
        LinkedHashSet<LocalDate> days = new LinkedHashSet<>();
        entries.forEach(e -> days.add(e.getAwardedAt().atZoneSameInstant(userZone).toLocalDate()));
        int streak = 0;
        LocalDate cursor = LocalDate.now(userZone);
        if (!days.contains(cursor)) cursor = cursor.minusDays(1);
        while (days.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return new ProgressSummaryResponse(total, level, into, 100 - into, entries.size(), streak);
    }

    private ZoneId userZone(UUID userId) {
        return userProfileRepository.findById(userId)
                .map(profile -> {
                    try {
                        return ZoneId.of(profile.getTimezone());
                    } catch (DateTimeException | NullPointerException ignored) {
                        return ZoneOffset.UTC;
                    }
                })
                .orElse(ZoneOffset.UTC);
    }

    private Mission ownedMission(UUID userId, UUID missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new IllegalArgumentException("Mission not found"));
        goalRepository.findById(mission.getGoalId())
                .filter(goal -> goal.getUserId().equals(userId))
                .orElseThrow(() -> new IllegalArgumentException("Mission not found"));
        return mission;
    }

    private void verifyReviewKey(String supplied) {
        if (reviewKey.isBlank() || supplied == null ||
                !MessageDigest.isEqual(reviewKey.getBytes(StandardCharsets.UTF_8),
                        supplied.getBytes(StandardCharsets.UTF_8))) {
            throw new IllegalArgumentException("Proof review is not configured or the review key is invalid");
        }
    }

    private ProofResponse response(ProofSubmission p) {
        return new ProofResponse(p.getId(), p.getMissionId(), p.getEvidenceType(), p.getEvidenceContent(),
                p.getStatus(), p.getReviewNote(), p.getSubmittedAt(), p.getReviewedAt());
    }
}

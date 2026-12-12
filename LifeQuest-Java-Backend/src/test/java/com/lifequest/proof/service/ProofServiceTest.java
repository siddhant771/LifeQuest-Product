package com.lifequest.proof.service;

import com.lifequest.achievement.service.AchievementService;
import com.lifequest.goal.repository.GoalRepository;
import com.lifequest.mission.entity.Mission;
import com.lifequest.mission.repository.MissionRepository;
import com.lifequest.proof.dto.ReviewProofRequest;
import com.lifequest.proof.entity.EvidenceType;
import com.lifequest.proof.entity.ProofSubmission;
import com.lifequest.proof.entity.ProofStatus;
import com.lifequest.proof.repository.ProofSubmissionRepository;
import com.lifequest.proof.repository.XpLedgerRepository;
import com.lifequest.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProofServiceTest {

    private ProofSubmissionRepository proofRepository;
    private XpLedgerRepository xpRepository;
    private MissionRepository missionRepository;
    private AchievementService achievementService;
    private ProofService service;
    private UUID userId;
    private UUID missionId;
    private UUID proofId;
    private Mission mission;
    private ProofSubmission proof;

    @BeforeEach
    void setUp() {
        proofRepository = mock(ProofSubmissionRepository.class);
        xpRepository = mock(XpLedgerRepository.class);
        missionRepository = mock(MissionRepository.class);
        GoalRepository goalRepository = mock(GoalRepository.class);
        achievementService = mock(AchievementService.class);
        service = new ProofService(
                proofRepository, xpRepository, missionRepository, goalRepository,
                mock(UserProfileRepository.class), "test-review-key", achievementService
        );

        userId = UUID.randomUUID();
        missionId = UUID.randomUUID();
        proofId = UUID.randomUUID();
        mission = mock(Mission.class);
        when(mission.getId()).thenReturn(missionId);
        when(mission.getXpReward()).thenReturn(40);
        when(mission.getTitle()).thenReturn("Read a chapter");
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(mission));

        proof = ProofSubmission.submit(missionId, userId, EvidenceType.TEXT, "Completed chapter notes");
        when(proofRepository.findByIdForUpdate(proofId)).thenReturn(Optional.of(proof));
        when(proofRepository.save(any(ProofSubmission.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(missionRepository.save(any(Mission.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void repeatedApprovalCannotAwardXpMoreThanOnce() {
        var response = service.review(proofId, new ReviewProofRequest(true, "Verified"), "test-review-key");

        assertEquals(ProofStatus.APPROVED, response.status());
        verify(xpRepository, times(1)).saveAndFlush(any());
        verify(achievementService, times(1)).evaluate(userId);

        assertThrows(IllegalArgumentException.class,
                () -> service.review(proofId, new ReviewProofRequest(true, "Verified again"), "test-review-key"));

        verify(xpRepository, times(1)).saveAndFlush(any());
        verify(achievementService, times(1)).evaluate(userId);
        verify(missionRepository, times(1)).save(mission);
    }

    @Test
    void reviewFailsClosedWhenKeyIsInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> service.review(proofId, new ReviewProofRequest(true, null), "wrong-key"));

        verifyNoInteractions(proofRepository, xpRepository, missionRepository, achievementService);
    }
}

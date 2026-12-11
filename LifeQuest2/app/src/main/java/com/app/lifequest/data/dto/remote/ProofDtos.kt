package com.app.lifequest.data.dto.remote

data class SubmitProofRequest(
    val evidenceType: String,
    val evidenceContent: String
)

data class ProofResponse(
    val id: String,
    val missionId: String,
    val evidenceType: String,
    val evidenceContent: String,
    val status: String,
    val reviewNote: String?,
    val submittedAt: String,
    val reviewedAt: String?
)

data class ProgressSummaryResponse(
    val totalXp: Int,
    val level: Int,
    val xpIntoLevel: Int,
    val xpToNextLevel: Int,
    val verifiedMissions: Long,
    val currentStreakDays: Int
)

CREATE TABLE proof_submissions (
    id UUID PRIMARY KEY,
    mission_id UUID NOT NULL REFERENCES missions(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    evidence_type VARCHAR(20) NOT NULL,
    evidence_content TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    review_note VARCHAR(1000),
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMPTZ,
    CONSTRAINT chk_proof_type CHECK (evidence_type IN ('TEXT', 'URL')),
    CONSTRAINT chk_proof_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT chk_proof_content CHECK (length(trim(evidence_content)) BETWEEN 10 AND 5000)
);

CREATE INDEX idx_proof_user_submitted ON proof_submissions (user_id, submitted_at DESC);
CREATE INDEX idx_proof_mission ON proof_submissions (mission_id, submitted_at DESC);
CREATE UNIQUE INDEX uq_one_pending_proof_per_mission ON proof_submissions (mission_id) WHERE status = 'PENDING';

CREATE TABLE xp_ledger (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    mission_id UUID NOT NULL REFERENCES missions(id) ON DELETE CASCADE,
    proof_id UUID NOT NULL UNIQUE REFERENCES proof_submissions(id) ON DELETE CASCADE,
    points INTEGER NOT NULL,
    reason VARCHAR(200) NOT NULL,
    awarded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_xp_mission UNIQUE (mission_id),
    CONSTRAINT chk_xp_points CHECK (points BETWEEN 0 AND 500)
);

CREATE INDEX idx_xp_user_awarded ON xp_ledger (user_id, awarded_at DESC);

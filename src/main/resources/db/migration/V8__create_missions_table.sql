CREATE TABLE missions (
    id UUID PRIMARY KEY,
    goal_id UUID NOT NULL,
    weekly_target_id UUID,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    mission_type VARCHAR(20) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    estimated_minutes INTEGER NOT NULL,
    scheduled_date DATE NOT NULL,
    due_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    xp_reward INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ,
    CONSTRAINT fk_missions_goal FOREIGN KEY (goal_id) REFERENCES goals(id) ON DELETE CASCADE,
    CONSTRAINT fk_missions_weekly_target FOREIGN KEY (weekly_target_id) REFERENCES weekly_targets(id) ON DELETE SET NULL,
    CONSTRAINT chk_mission_type CHECK (mission_type IN ('DAILY', 'WEEKLY', 'MILESTONE')),
    CONSTRAINT chk_mission_difficulty CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD', 'EXPERT')),
    CONSTRAINT chk_mission_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'SUBMITTED', 'COMPLETED', 'SKIPPED')),
    CONSTRAINT chk_mission_duration CHECK (estimated_minutes BETWEEN 1 AND 1440),
    CONSTRAINT chk_mission_xp CHECK (xp_reward BETWEEN 0 AND 500),
    CONSTRAINT chk_mission_due_date CHECK (due_date IS NULL OR due_date >= scheduled_date)
);

CREATE INDEX idx_missions_goal_schedule ON missions (goal_id, scheduled_date);
CREATE INDEX idx_missions_status_schedule ON missions (status, scheduled_date);
CREATE INDEX idx_missions_weekly_target ON missions (weekly_target_id) WHERE weekly_target_id IS NOT NULL;

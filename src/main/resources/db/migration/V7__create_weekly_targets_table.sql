CREATE TABLE weekly_targets (
    id UUID PRIMARY KEY,
    milestone_id UUID NOT NULL,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    week_number INTEGER NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_weekly_targets_milestone
        FOREIGN KEY (milestone_id) REFERENCES milestones(id) ON DELETE CASCADE,
    CONSTRAINT uk_weekly_target_milestone_week UNIQUE (milestone_id, week_number),
    CONSTRAINT chk_weekly_target_week CHECK (week_number > 0),
    CONSTRAINT chk_weekly_target_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT chk_weekly_target_dates CHECK (end_date >= start_date)
);

CREATE INDEX idx_weekly_targets_milestone_id ON weekly_targets(milestone_id);
CREATE INDEX idx_weekly_targets_milestone_week ON weekly_targets(milestone_id, week_number);

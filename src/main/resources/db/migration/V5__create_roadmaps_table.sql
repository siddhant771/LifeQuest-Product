CREATE TABLE roadmaps (
    id UUID PRIMARY KEY,
    goal_id UUID NOT NULL,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    version INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    start_date DATE NOT NULL,
    target_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_roadmaps_goal
        FOREIGN KEY (goal_id) REFERENCES goals(id) ON DELETE CASCADE,
    CONSTRAINT uk_roadmap_goal_version UNIQUE (goal_id, version),
    CONSTRAINT chk_roadmap_version CHECK (version > 0),
    CONSTRAINT chk_roadmap_status CHECK (status IN ('ACTIVE', 'COMPLETED', 'ARCHIVED')),
    CONSTRAINT chk_roadmap_dates CHECK (target_date IS NULL OR target_date >= start_date)
);

CREATE INDEX idx_roadmaps_goal_id ON roadmaps(goal_id);
CREATE INDEX idx_roadmaps_goal_status ON roadmaps(goal_id, status);

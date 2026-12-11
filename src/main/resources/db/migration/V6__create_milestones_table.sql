CREATE TABLE milestones (
    id UUID PRIMARY KEY,
    roadmap_id UUID NOT NULL,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    sequence_number INTEGER NOT NULL,
    start_date DATE NOT NULL,
    target_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_milestones_roadmap
        FOREIGN KEY (roadmap_id) REFERENCES roadmaps(id) ON DELETE CASCADE,
    CONSTRAINT uk_milestone_roadmap_sequence UNIQUE (roadmap_id, sequence_number),
    CONSTRAINT chk_milestone_sequence CHECK (sequence_number > 0),
    CONSTRAINT chk_milestone_status CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT chk_milestone_dates CHECK (target_date IS NULL OR target_date >= start_date)
);

CREATE INDEX idx_milestones_roadmap_id ON milestones(roadmap_id);
CREATE INDEX idx_milestones_roadmap_sequence ON milestones(roadmap_id, sequence_number);

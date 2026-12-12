CREATE TABLE goal_assessments (
    id UUID PRIMARY KEY,
    goal_id UUID NOT NULL REFERENCES goals(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    confidence_level INTEGER NOT NULL CHECK (confidence_level BETWEEN 1 AND 5),
    hours_per_week INTEGER NOT NULL CHECK (hours_per_week BETWEEN 1 AND 168),
    experience_level VARCHAR(20) NOT NULL CHECK (experience_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
    baseline_notes VARCHAR(2000),
    target_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_goal_assessments_goal_created ON goal_assessments(goal_id, created_at DESC);
CREATE INDEX idx_goal_assessments_user ON goal_assessments(user_id);

CREATE TABLE goals (
                       id UUID PRIMARY KEY,

                       user_id UUID NOT NULL,

                       title VARCHAR(150) NOT NULL,
                       description VARCHAR(1000),

                       category VARCHAR(50) NOT NULL,
                       current_level VARCHAR(50),
                       target_outcome VARCHAR(500),

                       start_date DATE NOT NULL,
                       target_date DATE,

                       daily_minutes INTEGER NOT NULL,

                       status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT fk_goals_user
                           FOREIGN KEY (user_id)
                               REFERENCES users(id)
                               ON DELETE CASCADE,

                       CONSTRAINT chk_goal_daily_minutes
                           CHECK (daily_minutes > 0),

                       CONSTRAINT chk_goal_status
                           CHECK (status IN ('ACTIVE', 'PAUSED', 'COMPLETED', 'ARCHIVED')),

                       CONSTRAINT chk_goal_dates
                           CHECK (target_date IS NULL OR target_date >= start_date)
);

CREATE INDEX idx_goals_user_id ON goals(user_id);
CREATE INDEX idx_goals_user_status ON goals(user_id, status);

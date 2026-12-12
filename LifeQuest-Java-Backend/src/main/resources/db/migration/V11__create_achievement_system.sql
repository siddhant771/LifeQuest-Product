CREATE TABLE achievement_definitions (
    achievement_key VARCHAR(60) PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(300) NOT NULL,
    icon VARCHAR(12) NOT NULL,
    metric VARCHAR(30) NOT NULL,
    threshold INTEGER NOT NULL CHECK (threshold > 0),
    sort_order INTEGER NOT NULL
);

CREATE TABLE user_achievements (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    achievement_key VARCHAR(60) NOT NULL REFERENCES achievement_definitions(achievement_key),
    unlocked_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, achievement_key)
);

CREATE INDEX idx_user_achievements_unlocked ON user_achievements(user_id, unlocked_at DESC);

INSERT INTO achievement_definitions
(achievement_key, title, description, icon, metric, threshold, sort_order)
VALUES
('FIRST_STEP', 'First Step', 'Get your first mission verified.', '🌱', 'MISSIONS', 1, 1),
('FIVE_WINS', 'Building Momentum', 'Complete five verified missions.', '🔥', 'MISSIONS', 5, 2),
('TEN_WINS', 'Consistent Builder', 'Complete ten verified missions.', '🏆', 'MISSIONS', 10, 3),
('XP_500', 'Rising Star', 'Earn 500 verified XP.', '⭐', 'XP', 500, 4),
('XP_1000', 'Quest Champion', 'Earn 1,000 verified XP.', '👑', 'XP', 1000, 5);

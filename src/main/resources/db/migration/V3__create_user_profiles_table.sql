CREATE TABLE user_profiles (
                               user_id UUID PRIMARY KEY,

                               bio VARCHAR(500),

                               avatar_url VARCHAR(500),

                               timezone VARCHAR(100) NOT NULL DEFAULT 'Asia/Kolkata',

                               onboarding_completed BOOLEAN NOT NULL DEFAULT FALSE,

                               created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               CONSTRAINT fk_user_profiles_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(id)
                                       ON DELETE CASCADE
);
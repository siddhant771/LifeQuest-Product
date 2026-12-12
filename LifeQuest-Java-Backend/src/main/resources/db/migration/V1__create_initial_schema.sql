CREATE TABLE app_health (
                            id BIGSERIAL PRIMARY KEY,
                            status VARCHAR(20) NOT NULL,
                            created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
ALTER TABLE missions ADD COLUMN recurrence_series_id UUID;
CREATE INDEX idx_missions_recurrence_series_id ON missions(recurrence_series_id);

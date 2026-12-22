ALTER TABLE voice_feedback_qr_presets ADD COLUMN project_id uuid;
ALTER TABLE voice_feedback ADD COLUMN qr_project_id uuid;
CREATE INDEX voice_feedback_qr_project_created ON voice_feedback(qr_project_id, created_at);

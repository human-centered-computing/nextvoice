ALTER TABLE voice_feedback DROP CONSTRAINT voice_feedback_kind;
ALTER TABLE voice_feedback ADD CONSTRAINT voice_feedback_kind CHECK (kind IN ('PROBLEM','SUGGESTION','REQUEST','COMPLAINT','OBJECTION','OTHER','APPRECIATION','THANKS'));
ALTER TABLE voice_feedback ADD COLUMN unit_id varchar(100);
ALTER TABLE voice_feedback ADD COLUMN unit_name varchar(200);
ALTER TABLE voice_feedback ADD COLUMN unit_kind varchar(24);
ALTER TABLE voice_feedback ADD COLUMN destination_type varchar(24) NOT NULL DEFAULT 'CENTRAL';
ALTER TABLE voice_feedback ADD COLUMN destination_id varchar(100) NOT NULL DEFAULT 'central-feedback';
ALTER TABLE voice_feedback ADD CONSTRAINT voice_feedback_destination CHECK ((destination_type='CENTRAL' AND unit_id IS NULL AND unit_name IS NULL AND unit_kind IS NULL) OR (destination_type='UNIT' AND unit_id IS NOT NULL AND unit_name IS NOT NULL AND destination_id=unit_id AND unit_kind IN ('UNIT','PROGRAM')));
CREATE INDEX voice_feedback_destination_idx ON voice_feedback(destination_type,destination_id);

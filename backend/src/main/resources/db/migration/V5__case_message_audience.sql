ALTER TABLE voice_case_events ADD COLUMN audience varchar(24) NOT NULL DEFAULT 'SUBMITTER';
ALTER TABLE voice_case_events ADD CONSTRAINT voice_case_message_audience CHECK (audience IN ('SUBMITTER','UNIT'));
ALTER TABLE voice_case_events ADD CONSTRAINT voice_case_unit_recipient CHECK (audience <> 'UNIT' OR (operation='ASSIGNED' AND unit_id IS NOT NULL));

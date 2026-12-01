ALTER TABLE voice_feedback DROP CONSTRAINT voice_feedback_status;
ALTER TABLE voice_feedback ADD CONSTRAINT voice_feedback_status CHECK(status IN ('RECEIVED','ASSIGNED','RESOLVED'));
ALTER TABLE voice_feedback ADD COLUMN case_version bigint NOT NULL DEFAULT 0;
ALTER TABLE voice_feedback ADD COLUMN current_unit_id varchar(100);
ALTER TABLE voice_feedback ADD COLUMN current_unit_name varchar(200);
ALTER TABLE voice_feedback ADD COLUMN current_unit_kind varchar(24);
ALTER TABLE voice_feedback ADD COLUMN resolved_at timestamp with time zone;
ALTER TABLE voice_feedback ADD COLUMN case_updated_at timestamp with time zone;
UPDATE voice_feedback SET case_updated_at=created_at;
ALTER TABLE voice_feedback ALTER COLUMN case_updated_at SET NOT NULL;
ALTER TABLE voice_feedback ADD CONSTRAINT voice_case_unit_snapshot CHECK ((current_unit_id IS NULL AND current_unit_name IS NULL AND current_unit_kind IS NULL) OR (current_unit_id IS NOT NULL AND current_unit_name IS NOT NULL AND current_unit_kind IN ('UNIT','PROGRAM')));
ALTER TABLE voice_feedback ADD CONSTRAINT voice_case_state CHECK ((status='RECEIVED' AND current_unit_id IS NULL AND resolved_at IS NULL) OR (status='ASSIGNED' AND current_unit_id IS NOT NULL AND resolved_at IS NULL) OR (status='RESOLVED' AND resolved_at IS NOT NULL));
CREATE TABLE voice_case_events (
    id uuid PRIMARY KEY,
    feedback_id uuid NOT NULL REFERENCES voice_feedback(public_id) ON DELETE RESTRICT,
    request_key uuid NOT NULL,
    payload_hash varchar(64) NOT NULL,
    operation varchar(24) NOT NULL CHECK(operation IN ('ASSIGNED','RESPONDED','RESOLVED')),
    message varchar(10000) NOT NULL,
    actor_subject varchar(200) NOT NULL,
    unit_id varchar(100),
    unit_name varchar(200),
    unit_kind varchar(24),
    case_version bigint NOT NULL,
    created_at timestamp with time zone NOT NULL,
    UNIQUE(feedback_id,request_key),
    UNIQUE(feedback_id,case_version)
);
CREATE INDEX voice_case_events_feedback ON voice_case_events(feedback_id,case_version);
CREATE INDEX voice_feedback_state_created ON voice_feedback(status,created_at DESC,id DESC);

ALTER TABLE voice_case_events DROP CONSTRAINT voice_case_message_audience;
ALTER TABLE voice_case_events ADD CONSTRAINT voice_case_message_audience CHECK (audience IN ('SUBMITTER','UNIT','CENTER'));
ALTER TABLE voice_case_events ADD CONSTRAINT voice_support_recipient CHECK (audience <> 'CENTER' OR (operation='RESPONDED' AND unit_id IS NOT NULL));
CREATE TABLE voice_unit_representatives (
 id uuid PRIMARY KEY,
 unit_id varchar(100) NOT NULL,
 unit_name varchar(200) NOT NULL,
 unit_kind varchar(24) NOT NULL CHECK(unit_kind IN ('UNIT','PROGRAM')),
 user_subject varchar(200) NOT NULL,
 display_name varchar(200) NOT NULL,
 active boolean NOT NULL DEFAULT true,
 version bigint NOT NULL DEFAULT 0,
 changed_at timestamp with time zone NOT NULL,
 UNIQUE(unit_id,user_subject)
);
CREATE INDEX voice_representative_user ON voice_unit_representatives(user_subject,active);
CREATE TABLE voice_representative_audit (
 id uuid PRIMARY KEY,
 membership_id uuid NOT NULL REFERENCES voice_unit_representatives(id),
 actor_subject varchar(200) NOT NULL,
 active boolean NOT NULL,
 version bigint NOT NULL,
 created_at timestamp with time zone NOT NULL
);
CREATE INDEX voice_feedback_current_unit ON voice_feedback(current_unit_id,created_at DESC);

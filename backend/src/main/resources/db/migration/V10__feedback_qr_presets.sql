CREATE TABLE voice_feedback_qr_presets (
  owner_subject varchar(200) NOT NULL,
  id uuid NOT NULL,
  kind varchar(24) NOT NULL,
  topic varchar(72) NOT NULL,
  place varchar(48) NOT NULL,
  target varchar(100) NOT NULL,
  prepared_text varchar(250) NOT NULL,
  storage_object_id uuid NOT NULL,
  storage_version uuid NOT NULL,
  created_at timestamp with time zone NOT NULL,
  PRIMARY KEY (id)
);
CREATE INDEX voice_qr_preset_owner_created ON voice_feedback_qr_presets(owner_subject,created_at);

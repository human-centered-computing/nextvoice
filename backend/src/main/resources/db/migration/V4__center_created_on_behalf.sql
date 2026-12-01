ALTER TABLE voice_feedback ADD COLUMN created_by_subject varchar(200);
UPDATE voice_feedback SET created_by_subject=owner_subject;
ALTER TABLE voice_feedback ALTER COLUMN created_by_subject SET NOT NULL;
ALTER TABLE voice_feedback ADD COLUMN created_via varchar(24) NOT NULL DEFAULT 'SELF';
ALTER TABLE voice_feedback ADD COLUMN beneficiary_label varchar(200);
ALTER TABLE voice_feedback ADD CONSTRAINT voice_created_via CHECK(created_via IN ('SELF','NEXTVOICE_CENTER'));
ALTER TABLE voice_feedback DROP CONSTRAINT voice_feedback_owner_request;
ALTER TABLE voice_feedback ADD CONSTRAINT voice_feedback_creator_request UNIQUE(created_by_subject,request_key);

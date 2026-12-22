ALTER TABLE voice_feedback ADD COLUMN intake_channel varchar(24);
ALTER TABLE voice_feedback ADD CONSTRAINT voice_intake_channel CHECK (
    intake_channel IS NULL OR (created_via = 'NEXTVOICE_CENTER'
        AND intake_channel IN ('PHONE', 'IN_PERSON', 'EMAIL', 'OTHER'))
);

CREATE TABLE voice_independent_reviews (
    id uuid PRIMARY KEY,
    feedback_id uuid NOT NULL REFERENCES voice_feedback(public_id) ON DELETE RESTRICT,
    resolution_event_id uuid NOT NULL REFERENCES voice_case_events(id) ON DELETE RESTRICT,
    request_key uuid NOT NULL,
    requested_case_version bigint NOT NULL CHECK (requested_case_version >= 0),
    reason varchar(5000) NOT NULL,
    requested_at timestamp with time zone NOT NULL,
    UNIQUE (feedback_id, request_key),
    UNIQUE (resolution_event_id)
);
CREATE INDEX voice_independent_reviews_queue ON voice_independent_reviews(requested_at DESC,id DESC);

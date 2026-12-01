CREATE TABLE voice_closure_requests (
 id uuid PRIMARY KEY,
 feedback_id uuid NOT NULL REFERENCES voice_feedback(public_id),
 request_key uuid NOT NULL,
 requested_version bigint NOT NULL,
 state varchar(24) NOT NULL CHECK(state IN ('REQUESTED','CONFIRMED','REJECTED')),
 created_at timestamp with time zone NOT NULL,
 responded_at timestamp with time zone,
 response_key uuid,
 response_hash varchar(64),
 rating_status varchar(24),
 score integer,
 comment varchar(5000),
 UNIQUE(feedback_id,request_key),
 CHECK ((rating_status IS NULL AND score IS NULL) OR (rating_status IS NOT NULL AND ((rating_status='RESPONDED' AND score IS NOT NULL AND score BETWEEN 1 AND 10) OR (rating_status IN ('DECLINED','NOT_APPLICABLE') AND score IS NULL))))
);
CREATE INDEX voice_closure_case ON voice_closure_requests(feedback_id,created_at DESC);
CREATE TABLE voice_result_outbox (
 id uuid PRIMARY KEY,
 assessment_id uuid NOT NULL REFERENCES voice_closure_requests(id),
 feedback_id uuid NOT NULL REFERENCES voice_feedback(public_id),
 payload text NOT NULL,
 created_at timestamp with time zone NOT NULL,
 delivered_at timestamp with time zone
);

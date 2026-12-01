ALTER TABLE voice_case_events ADD COLUMN origin varchar(24) NOT NULL DEFAULT 'CENTER';
UPDATE voice_case_events SET origin='UNIT' WHERE audience='CENTER';
ALTER TABLE voice_case_events ADD CONSTRAINT voice_event_origin CHECK(origin IN ('OWNER','CENTER','UNIT'));
ALTER TABLE voice_closure_requests ADD COLUMN assessment_status varchar(24);
UPDATE voice_closure_requests SET assessment_status=rating_status WHERE responded_at IS NOT NULL;
ALTER TABLE voice_closure_requests ADD CONSTRAINT voice_assessment_status CHECK (assessment_status IS NULL OR assessment_status IN ('RESPONDED','DECLINED','NOT_APPLICABLE','WITHDRAWN'));
ALTER TABLE voice_closure_requests ADD COLUMN assessment_revision bigint NOT NULL DEFAULT 0;
ALTER TABLE voice_closure_requests ADD COLUMN assessment_updated_at timestamp with time zone;
UPDATE voice_closure_requests SET assessment_revision=1,assessment_updated_at=responded_at WHERE responded_at IS NOT NULL;
CREATE TABLE voice_assessment_revisions (
 request_id uuid NOT NULL REFERENCES voice_closure_requests(id),
 revision bigint NOT NULL,
 request_key uuid NOT NULL,
 payload_hash varchar(64) NOT NULL,
 rating_status varchar(24) NOT NULL,
 score integer,
 comment varchar(5000),
 created_at timestamp with time zone NOT NULL,
 PRIMARY KEY(request_id,revision), UNIQUE(request_id,request_key),
 CHECK ((rating_status='RESPONDED' AND score IS NOT NULL AND score BETWEEN 1 AND 10) OR (rating_status IN ('DECLINED','NOT_APPLICABLE','WITHDRAWN') AND score IS NULL))
);
INSERT INTO voice_assessment_revisions(request_id,revision,request_key,payload_hash,rating_status,score,comment,created_at)
 SELECT id,1,response_key,response_hash,rating_status,score,comment,responded_at FROM voice_closure_requests WHERE responded_at IS NOT NULL;

package org.hcc.nextvoice;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="voice_closure_requests")
class ClosureRequest {
 @Id UUID id;
 @Column(name="feedback_id",nullable=false) UUID feedbackId;
 @Column(name="request_key",nullable=false) UUID requestKey;
 @Column(name="requested_version",nullable=false) long requestedVersion;
 @Column(nullable=false,length=24) String state;
 @Column(name="created_at",nullable=false) Instant createdAt;
 @Column(name="responded_at") Instant respondedAt;
 @Column(name="response_key") UUID responseKey;
 @Column(name="response_hash",length=64) String responseHash;
 @Column(name="rating_status",length=24) String ratingStatus;
 Integer score;
 @Column(length=5000) String comment;
 @Column(name="assessment_status",length=24) String assessmentStatus;
 @Column(name="assessment_revision",nullable=false) long assessmentRevision;
 @Column(name="assessment_updated_at") Instant assessmentUpdatedAt;
 protected ClosureRequest(){}
}

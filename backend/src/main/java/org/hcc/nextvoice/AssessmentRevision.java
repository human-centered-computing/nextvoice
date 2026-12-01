package org.hcc.nextvoice;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="voice_assessment_revisions") @IdClass(AssessmentRevision.Key.class)
class AssessmentRevision {
 public static class Key implements Serializable {public UUID requestId;public long revision;public Key(){}public boolean equals(Object other){return other instanceof Key k&&java.util.Objects.equals(requestId,k.requestId)&&revision==k.revision;}public int hashCode(){return java.util.Objects.hash(requestId,revision);}}
 @Id @Column(name="request_id") UUID requestId;@Id long revision;
 @Column(name="request_key",nullable=false) UUID requestKey;
 @Column(name="payload_hash",nullable=false,length=64) String payloadHash;
 @Column(name="rating_status",nullable=false,length=24) String ratingStatus;
 Integer score;@Column(length=5000) String comment;
 @Column(name="created_at",nullable=false) Instant createdAt;
 protected AssessmentRevision(){}
}

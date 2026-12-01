package org.hcc.nextvoice;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="voice_result_outbox")
class ResultOutbox {
 @Id UUID id;
 @Column(name="assessment_id",nullable=false) UUID assessmentId;
 @Column(name="feedback_id",nullable=false) UUID feedbackId;
 @Column(nullable=false,columnDefinition="text") String payload;
 @Column(name="created_at",nullable=false) Instant createdAt;
 @Column(name="delivered_at") Instant deliveredAt;
 protected ResultOutbox(){}
}

package org.hcc.nextvoice;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="voice_case_events")
class CaseEvent {
    @Id UUID id;
    @Column(name="feedback_id",nullable=false) UUID feedbackId;
    @Column(name="request_key",nullable=false) UUID requestKey;
    @Column(name="payload_hash",nullable=false,length=64) String payloadHash;
    @Column(nullable=false,length=24) String operation;
    @Column(nullable=false,length=10000) String message;
    @Column(nullable=false,length=24) String audience;
    @Column(name="actor_subject",nullable=false,length=200) String actor;
    @Column(name="unit_id",length=100) String unitId;
    @Column(name="unit_name",length=200) String unitName;
    @Column(name="unit_kind",length=24) String unitKind;
    @Column(name="case_version",nullable=false) long caseVersion;
    @Column(name="created_at",nullable=false) Instant createdAt;
    @Column(nullable=false,length=24) String origin="CENTER";
    protected CaseEvent(){}
}

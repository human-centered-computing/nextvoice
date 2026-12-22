package org.hcc.nextvoice;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "voice_feedback")
class Feedback {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(name="public_id", nullable=false, unique=true) UUID publicId;
    @Column(name="owner_subject",updatable=false, nullable=false, length=200) String owner;
    @Column(name="request_key", nullable=false) UUID requestKey;
    @Column(name="payload_hash", nullable=false, length=64) String payloadHash;
    @Column(nullable=false, length=24) String kind;
    @Column(nullable=false, length=160) String title;
    @Column(nullable=false, length=10000) String description;
    @Column(name="content_language", nullable=false, length=2) String language;
    @Column(nullable=false, length=24) String status;
    @Column(name="created_at",updatable=false, nullable=false) Instant createdAt;
    @Column(name="unit_id",updatable=false,length=100) String unitId;
    @Column(name="unit_name",updatable=false,length=200) String unitName;
    @Column(name="unit_kind",updatable=false,length=24) String unitKind;
    @Column(name="destination_type",updatable=false,nullable=false,length=24) String destinationType;
    @Column(name="destination_id",updatable=false,nullable=false,length=100) String destinationId;
    @Version @Column(name="case_version",nullable=false) long caseVersion;
    @Column(name="current_unit_id",length=100) String currentUnitId;
    @Column(name="current_unit_name",length=200) String currentUnitName;
    @Column(name="current_unit_kind",length=24) String currentUnitKind;
    @Column(name="case_updated_at",nullable=false) Instant caseUpdatedAt;
    @Column(name="resolved_at") Instant resolvedAt;
    @Column(name="created_by_subject",updatable=false,nullable=false,length=200) String createdBy;
    @Column(name="intake_channel",updatable=false,length=24) String intakeChannel;
    @Column(name="created_via",updatable=false,nullable=false,length=24) String createdVia;
    @Column(name="beneficiary_label",updatable=false,length=200) String beneficiaryLabel;
    @Column(name="qr_project_id",updatable=false) UUID qrProjectId;
    protected Feedback() { }
}

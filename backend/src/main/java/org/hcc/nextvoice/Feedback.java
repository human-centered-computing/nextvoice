package org.hcc.nextvoice;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "voice_feedback")
class Feedback {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(name="public_id", nullable=false, unique=true) UUID publicId;
    @Column(name="owner_subject", nullable=false, length=200) String owner;
    @Column(name="request_key", nullable=false) UUID requestKey;
    @Column(name="payload_hash", nullable=false, length=64) String payloadHash;
    @Column(nullable=false, length=24) String kind;
    @Column(nullable=false, length=160) String title;
    @Column(nullable=false, length=10000) String description;
    @Column(name="content_language", nullable=false, length=2) String language;
    @Column(nullable=false, length=24) String status;
    @Column(name="created_at", nullable=false) Instant createdAt;
    @Column(name="unit_id",length=100) String unitId;
    @Column(name="unit_name",length=200) String unitName;
    @Column(name="unit_kind",length=24) String unitKind;
    @Column(name="destination_type",nullable=false,length=24) String destinationType;
    @Column(name="destination_id",nullable=false,length=100) String destinationId;
    protected Feedback() { }
}

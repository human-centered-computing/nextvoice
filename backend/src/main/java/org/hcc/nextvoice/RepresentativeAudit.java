package org.hcc.nextvoice;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="voice_representative_audit")
class RepresentativeAudit {
 @Id UUID id;
 @Column(name="membership_id",nullable=false) UUID membershipId;
 @Column(name="actor_subject",nullable=false,length=200) String actor;
 @Column(nullable=false) boolean active;
 @Column(nullable=false) long version;
 @Column(name="created_at",nullable=false) Instant createdAt;
 protected RepresentativeAudit(){}
}

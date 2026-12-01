package org.hcc.nextvoice;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="voice_unit_representatives")
class UnitRepresentative {
 @Id UUID id;
 @Column(name="unit_id",nullable=false,length=100) String unitId;
 @Column(name="unit_name",nullable=false,length=200) String unitName;
 @Column(name="unit_kind",nullable=false,length=24) String unitKind;
 @Column(name="user_subject",nullable=false,length=200) String userSubject;
 @Column(name="display_name",nullable=false,length=200) String displayName;
 @Column(nullable=false) boolean active;
 @Version long version;
 @Column(name="changed_at",nullable=false) Instant changedAt;
 protected UnitRepresentative(){}
}

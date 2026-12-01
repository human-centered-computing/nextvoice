package org.hcc.nextvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
interface RepresentativeAuditRepository extends JpaRepository<RepresentativeAudit,UUID>{}

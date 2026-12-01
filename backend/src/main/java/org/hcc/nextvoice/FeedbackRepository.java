package org.hcc.nextvoice;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

interface FeedbackRepository extends JpaRepository<Feedback, Long>,org.springframework.data.jpa.repository.JpaSpecificationExecutor<Feedback> {
    Optional<Feedback> findByPublicId(UUID publicId);
    Page<Feedback> findByCurrentUnitIdIn(java.util.Collection<String> units,Pageable page);
    Page<Feedback> findByStatus(String status,Pageable page);
    Optional<Feedback> findByPublicIdAndOwner(UUID publicId, String owner);
    Optional<Feedback> findByCreatedByAndRequestKey(String createdBy, UUID requestKey);
    Page<Feedback> findByOwnerOrderByCreatedAtDescIdDesc(String owner, Pageable page);
}

package org.hcc.nextvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
interface AssessmentRevisionRepository extends JpaRepository<AssessmentRevision,AssessmentRevision.Key>{
 Optional<AssessmentRevision> findByRequestIdAndRequestKey(UUID requestId,UUID requestKey);
 Optional<AssessmentRevision> findFirstByRequestIdOrderByRevisionDesc(UUID requestId);
 List<AssessmentRevision> findByRequestIdOrderByRevisionAsc(UUID requestId);
}

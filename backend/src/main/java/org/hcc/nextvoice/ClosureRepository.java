package org.hcc.nextvoice;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.*;
interface ClosureRepository extends JpaRepository<ClosureRequest,UUID>{
 List<ClosureRequest> findByFeedbackIdOrderByCreatedAtDesc(UUID feedbackId);
 Optional<ClosureRequest> findFirstByFeedbackIdOrderByCreatedAtDesc(UUID feedbackId);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from ClosureRequest c where c.id=:id") Optional<ClosureRequest> locked(UUID id);
}

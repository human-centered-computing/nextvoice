package org.hcc.nextvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
interface CaseEventRepository extends JpaRepository<CaseEvent,UUID>{
    Optional<CaseEvent> findByFeedbackIdAndRequestKey(UUID feedbackId,UUID requestKey);
    List<CaseEvent> findByFeedbackIdOrderByCaseVersionAsc(UUID feedbackId);
}

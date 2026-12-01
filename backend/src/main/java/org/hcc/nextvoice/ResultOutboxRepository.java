package org.hcc.nextvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
interface ResultOutboxRepository extends JpaRepository<ResultOutbox,UUID>{List<ResultOutbox> findFirst50ByDeliveredAtIsNullOrderByCreatedAtAsc();}

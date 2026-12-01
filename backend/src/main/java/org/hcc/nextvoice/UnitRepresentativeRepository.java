package org.hcc.nextvoice;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.*;
interface UnitRepresentativeRepository extends JpaRepository<UnitRepresentative,UUID> {
 List<UnitRepresentative> findByUnitIdOrderByDisplayNameAsc(String unitId);
 List<UnitRepresentative> findByUserSubjectAndActiveTrue(String subject);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from UnitRepresentative r where r.id=:id") Optional<UnitRepresentative> locked(UUID id);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from UnitRepresentative r where r.unitId=:unit and r.userSubject=:subject and r.active=true") Optional<UnitRepresentative> authorized(String unit,String subject);
}

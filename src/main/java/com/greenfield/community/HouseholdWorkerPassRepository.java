package com.greenfield.community;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface HouseholdWorkerPassRepository extends JpaRepository<HouseholdWorkerPass,Long>{
 List<HouseholdWorkerPass> findByResidentOrderByCreatedAtDesc(User resident);
 Optional<HouseholdWorkerPass> findByPassCode(String code);
}

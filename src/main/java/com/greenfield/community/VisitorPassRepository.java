package com.greenfield.community;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface VisitorPassRepository extends JpaRepository<VisitorPass,Long>{List<VisitorPass> findByResidentOrderByCreatedAtDesc(User u); Optional<VisitorPass> findByPassCode(String code); long countByStatus(VisitorStatus s);}
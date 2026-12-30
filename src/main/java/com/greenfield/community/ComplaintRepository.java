package com.greenfield.community;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ComplaintRepository extends JpaRepository<Complaint,Long>{List<Complaint> findByResidentOrderByCreatedAtDesc(User u); List<Complaint> findByAssignedStaffOrderByCreatedAtDesc(User u); long countByStatus(ComplaintStatus s);}
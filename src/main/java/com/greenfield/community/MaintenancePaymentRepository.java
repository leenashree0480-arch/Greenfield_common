package com.greenfield.community;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface MaintenancePaymentRepository extends JpaRepository<MaintenancePayment,Long>{List<MaintenancePayment> findByResidentOrderByPaidDateDesc(User u); Optional<MaintenancePayment> findByResidentAndMonth(User u,String month);}
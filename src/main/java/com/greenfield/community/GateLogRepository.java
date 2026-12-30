package com.greenfield.community;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface GateLogRepository extends JpaRepository<GateLog,Long>{List<GateLog> findAllByOrderByEventTimeDesc();}
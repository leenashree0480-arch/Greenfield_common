package com.greenfield.community;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface NoticeRepository extends JpaRepository<Notice,Long>{List<Notice> findAllByOrderByPostedAtDesc();}
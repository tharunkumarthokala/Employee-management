package com.cognizant.ems.repository;
import com.cognizant.ems.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ActivityLogRepository extends JpaRepository<ActivityLog,Long> { java.util.List<ActivityLog> findTop100ByOrderByCreatedAtDesc(); }

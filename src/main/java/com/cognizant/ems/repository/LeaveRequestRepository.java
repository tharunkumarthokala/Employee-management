package com.cognizant.ems.repository;
import com.cognizant.ems.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest,Long> { java.util.List<LeaveRequest> findAllByOrderByAppliedOnDesc(); }

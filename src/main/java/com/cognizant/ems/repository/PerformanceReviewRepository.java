package com.cognizant.ems.repository;
import com.cognizant.ems.model.PerformanceReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PerformanceReviewRepository extends JpaRepository<PerformanceReview,Long> { java.util.List<PerformanceReview> findAllByOrderByReviewDateDesc(); }

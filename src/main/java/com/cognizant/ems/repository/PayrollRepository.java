package com.cognizant.ems.repository;
import com.cognizant.ems.model.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PayrollRepository extends JpaRepository<Payroll,Long> { java.util.List<Payroll> findAllByOrderByPayPeriodDesc(); }

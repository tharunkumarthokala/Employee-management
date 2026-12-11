package com.cognizant.ems.repository;
import com.cognizant.ems.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface EmployeeRepository extends JpaRepository<Employee,Long> { java.util.List< Employee > findByArchivedFalseOrderByIdDesc(); java.util.List<Employee> findByArchivedTrueOrderByIdDesc(); java.util.List<Employee> findByArchivedFalseAndFirstNameContainingIgnoreCaseOrArchivedFalseAndLastNameContainingIgnoreCaseOrArchivedFalseAndEmailContainingIgnoreCase(String a,String b,String c); }

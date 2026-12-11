package com.cognizant.ems.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="leave_requests")
public class LeaveRequest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Employee employee;
    @Column(nullable=false) private String leaveType;
    @Column(nullable=false) private LocalDate startDate;
    @Column(nullable=false) private LocalDate endDate;
    @Column(length=1000) private String reason;
    @Column(nullable=false) private String status="Pending";
    private LocalDate appliedOn=LocalDate.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;}
    public String getLeaveType(){return leaveType;} public void setLeaveType(String v){leaveType=v;}
    public LocalDate getStartDate(){return startDate;} public void setStartDate(LocalDate v){startDate=v;}
    public LocalDate getEndDate(){return endDate;} public void setEndDate(LocalDate v){endDate=v;}
    public String getReason(){return reason;} public void setReason(String v){reason=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDate getAppliedOn(){return appliedOn;} public void setAppliedOn(LocalDate v){appliedOn=v;}
}

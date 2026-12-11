package com.cognizant.ems.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.YearMonth;

@Entity
@Table(name="payroll_records")
public class Payroll {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Employee employee;
    @Column(nullable=false) private String payPeriod;
    @Column(nullable=false, precision=14, scale=2) private BigDecimal basicSalary;
    @Column(precision=14, scale=2) private BigDecimal allowances=BigDecimal.ZERO;
    @Column(precision=14, scale=2) private BigDecimal deductions=BigDecimal.ZERO;
    @Column(nullable=false, precision=14, scale=2) private BigDecimal netPay;
    @Column(nullable=false) private String status="Draft";
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;}
    public String getPayPeriod(){return payPeriod;} public void setPayPeriod(String v){payPeriod=v;}
    public BigDecimal getBasicSalary(){return basicSalary;} public void setBasicSalary(BigDecimal v){basicSalary=v;}
    public BigDecimal getAllowances(){return allowances;} public void setAllowances(BigDecimal v){allowances=v;}
    public BigDecimal getDeductions(){return deductions;} public void setDeductions(BigDecimal v){deductions=v;}
    public BigDecimal getNetPay(){return netPay;} public void setNetPay(BigDecimal v){netPay=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
}

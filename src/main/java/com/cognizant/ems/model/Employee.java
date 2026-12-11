package com.cognizant.ems.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max=60) private String firstName;
    @NotBlank @Size(max=60) private String lastName;
    @NotBlank @Email @Column(nullable=false, unique=true) private String email;
    @Pattern(regexp="^[0-9+() -]{7,20}$", message="Enter a valid phone number") private String phone;
    @NotBlank private String department;
    @NotBlank private String designation;
    @NotBlank private String city;
    @NotNull @DecimalMin("0.0") private BigDecimal salary;
    @NotBlank private String status = "Active";
    @NotBlank private String employmentType = "Full Time";
    @NotNull private LocalDate joinDate;
    private boolean archived = false;

    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getFirstName(){return firstName;} public void setFirstName(String v){firstName=v;}
    public String getLastName(){return lastName;} public void setLastName(String v){lastName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    public String getDesignation(){return designation;} public void setDesignation(String v){designation=v;}
    public String getCity(){return city;} public void setCity(String v){city=v;}
    public BigDecimal getSalary(){return salary;} public void setSalary(BigDecimal v){salary=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getEmploymentType(){return employmentType;} public void setEmploymentType(String v){employmentType=v;}
    public LocalDate getJoinDate(){return joinDate;} public void setJoinDate(LocalDate v){joinDate=v;}
    public boolean isArchived(){return archived;} public void setArchived(boolean v){archived=v;}
    public String getFullName(){return firstName+" "+lastName;}
}

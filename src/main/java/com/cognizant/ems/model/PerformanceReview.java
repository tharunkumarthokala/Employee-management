package com.cognizant.ems.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="performance_reviews")
public class PerformanceReview {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Employee employee;
    private LocalDate reviewDate;
    private String reviewPeriod;
    private Integer rating;
    @Column(length=2000) private String feedback;
    @Column(length=1000) private String goals;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;}
    public LocalDate getReviewDate(){return reviewDate;} public void setReviewDate(LocalDate v){reviewDate=v;}
    public String getReviewPeriod(){return reviewPeriod;} public void setReviewPeriod(String v){reviewPeriod=v;}
    public Integer getRating(){return rating;} public void setRating(Integer v){rating=v;}
    public String getFeedback(){return feedback;} public void setFeedback(String v){feedback=v;}
    public String getGoals(){return goals;} public void setGoals(String v){goals=v;}
}

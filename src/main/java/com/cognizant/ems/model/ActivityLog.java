package com.cognizant.ems.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="activity_logs")
public class ActivityLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private LocalDateTime createdAt=LocalDateTime.now();
    private String category;
    private String message;
    public ActivityLog() {}
    public ActivityLog(String category,String message){this.category=category;this.message=message;this.createdAt=LocalDateTime.now();}
    public Long getId(){return id;} public LocalDateTime getCreatedAt(){return createdAt;}
    public String getCategory(){return category;} public String getMessage(){return message;}
}

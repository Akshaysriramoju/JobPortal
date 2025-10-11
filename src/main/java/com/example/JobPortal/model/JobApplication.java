package com.example.JobPortal.model;

import jakarta.persistence.*;

@Entity
@Table(name="job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String applicantName;
    private String applicantEmail;

    // ✅ Reference to User entity
    @ManyToOne
    @JoinColumn(name="user_id")
    private User applicantUser;

    // Reference to Job entity
    @ManyToOne
    @JoinColumn(name="job_id")
    private Job job;

    public JobApplication() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getApplicantName() { return applicantName; }
    public void setApplicantName(String applicantName) { this.applicantName = applicantName; }

    public String getApplicantEmail() { return applicantEmail; }
    public void setApplicantEmail(String applicantEmail) { this.applicantEmail = applicantEmail; }

    public User getApplicantUser() { return applicantUser; }
    public void setApplicantUser(User applicantUser) { this.applicantUser = applicantUser; }

    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }

    // Optional helper method
    public String getApplicant() { 
        return applicantName + " <" + applicantEmail + ">"; 
    }
}

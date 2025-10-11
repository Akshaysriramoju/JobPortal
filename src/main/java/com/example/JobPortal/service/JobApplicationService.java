package com.example.JobPortal.service;

import com.example.JobPortal.model.Job;
import com.example.JobPortal.model.JobApplication;
import com.example.JobPortal.model.User;
import com.example.JobPortal.repository.JobApplicationRepository;
import com.example.JobPortal.repository.JobRepository;
import com.example.JobPortal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobApplicationService {

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    // Apply using simple IDs
    public JobApplication apply(Long userId, Long jobId) {
        if (userId == null || jobId == null) {
            throw new RuntimeException("UserId and JobId must not be null");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with ID: " + jobId));

        JobApplication application = new JobApplication();
        application.setApplicantUser(user);
        application.setApplicantName(user.getUsername());
        application.setApplicantEmail(user.getUsername() + "@gmail.com");
        application.setJob(job);

        return applicationRepository.save(application);
    }

    public List<JobApplication> getAllApplications() {
        return applicationRepository.findAll();
    }

    public List<JobApplication> getApplicationsByUserId(Long userId) {
        return applicationRepository.findAll().stream()
                .filter(app -> app.getApplicantUser() != null && app.getApplicantUser().getId().equals(userId))
                .toList();
    }

    public List<JobApplication> getApplicationsByJobId(Long jobId) {
        return applicationRepository.findAll().stream()
                .filter(app -> app.getJob() != null && app.getJob().getId().equals(jobId))
                .toList();
    }
}

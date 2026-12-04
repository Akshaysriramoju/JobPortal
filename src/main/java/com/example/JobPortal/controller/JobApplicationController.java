package com.example.JobPortal.controller;

import com.example.JobPortal.dto.JobApplicationRequest;
import com.example.JobPortal.model.JobApplication;
import com.example.JobPortal.service.JobApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/applications")
public class JobApplicationController {

    @Autowired
    private JobApplicationService applicationService;

    // Apply for a job using simple IDs
    @PostMapping
    public ResponseEntity<?> apply(@RequestBody JobApplicationRequest request) {
        if (request.getUserId() == null || request.getJobId() == null) {
            return ResponseEntity.badRequest().body("UserId and JobId must not be null");
        }

        try {
            JobApplication application = applicationService.apply(request.getUserId(), request.getJobId(), null);
            return ResponseEntity.ok(application);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all applications
    @GetMapping
    public List<JobApplication> getAllApplications() {
        return applicationService.getAllApplications();
    }

    // Get applications by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getByUserId(@PathVariable Long userId) {
        if (userId == null) {
            return ResponseEntity.badRequest().body("UserId must not be null");
        }
        return ResponseEntity.ok(applicationService.getApplicationsByUserId(userId));
    }

    // Get applications by job ID
    @GetMapping("/job/{jobId}")
    public ResponseEntity<?> getByJobId(@PathVariable Long jobId) {
        if (jobId == null) {
            return ResponseEntity.badRequest().body("JobId must not be null");
        }
        return ResponseEntity.ok(applicationService.getApplicationsByJobId(jobId));
    }
}

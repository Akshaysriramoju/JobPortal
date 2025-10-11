package com.example.JobPortal.repository;

import com.example.JobPortal.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> { }

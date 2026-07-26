package com.ritesh.hireflow.service;

import com.ritesh.hireflow.dto.JobRequest;
import com.ritesh.hireflow.dto.JobResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface JobService {
    JobResponse createJob(JobRequest jobRequest);
    List<JobResponse> getAllJobs();
    JobResponse getJobById(Long jobId);
    JobResponse updateJob(Long id,JobRequest jobRequest);
    void deleteJobById(Long jobId);
    Page<JobResponse> getJobs(String title, String location, int page, int size, String sortBy, String direction);
}

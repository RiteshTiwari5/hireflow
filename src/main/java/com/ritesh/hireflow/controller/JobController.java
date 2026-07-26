package com.ritesh.hireflow.controller;

import com.ritesh.hireflow.dto.JobRequest;
import com.ritesh.hireflow.dto.JobResponse;
import com.ritesh.hireflow.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {
    private final JobService jobService;
    @PostMapping
    public JobResponse createJob(@Valid @RequestBody JobRequest request){

        return jobService.createJob(request);
    }
    @GetMapping
    public List<JobResponse> getAllJobs(){

        return jobService.getAllJobs();
    }
    @GetMapping("/{id}")
    public JobResponse getJobById(@PathVariable Long id) {

        return jobService.getJobById(id);
    }
    @PutMapping("/{id}")
    public JobResponse updateJob(@PathVariable Long id,
                                 @RequestBody JobRequest request) {

        return jobService.updateJob(id, request);
    }
    @DeleteMapping("/{id}")
    public String deleteJob(@PathVariable Long id) {

        jobService.deleteJobById(id);

        return "Job deleted successfully";
    }
    @GetMapping("/search")
    public ResponseEntity<Page<JobResponse>> searchJobs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {

        return ResponseEntity.ok(
                jobService.getJobs(
                        title,
                        location,
                        page,
                        size,
                        sortBy,
                        direction
                )
        );
    }


}

package com.ritesh.hireflow.controller;

import com.ritesh.hireflow.dto.ApplicantResponse;
import com.ritesh.hireflow.dto.ApplicationResponse;
import com.ritesh.hireflow.dto.FinalDecisionRequest;
import com.ritesh.hireflow.dto.UpdateApplicationStatusRequest;
import com.ritesh.hireflow.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {
    private final ApplicationService applicationService;
    @PostMapping("/{jobId}")
    public ApplicationResponse applyJob(@PathVariable Long jobId) {
        return applicationService.applyJob(jobId);
    }
    @GetMapping("/my")
    public List<ApplicationResponse> getMyApplications() {
        return applicationService.getMyApplications();
    }
    @GetMapping("/job/{jobId}")
    public List<ApplicantResponse> getJobApplications(@PathVariable Long jobId) {
        return applicationService.getApplicantsByJob(jobId);
    }
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<ApplicationResponse> updateApplicationStatus(@PathVariable Long applicationId, @Valid @RequestBody UpdateApplicationStatusRequest request){
        return ResponseEntity.ok(applicationService.updateApplicationStatus(applicationId, request));
    }
    @PutMapping("/{applicationId}/decision")
    public ResponseEntity<ApplicationResponse> finalDecision(@PathVariable Long applicationId, @Valid @RequestBody FinalDecisionRequest request){
        return ResponseEntity.ok(applicationService.finalDecision(applicationId, request));
    }
}

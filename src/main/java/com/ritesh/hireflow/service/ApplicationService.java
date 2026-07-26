package com.ritesh.hireflow.service;

import com.ritesh.hireflow.dto.ApplicantResponse;
import com.ritesh.hireflow.dto.ApplicationResponse;
import com.ritesh.hireflow.dto.FinalDecisionRequest;
import com.ritesh.hireflow.dto.UpdateApplicationStatusRequest;
import com.ritesh.hireflow.entity.enums.ApplicationStatus;

import java.util.List;

public interface ApplicationService {
    ApplicationResponse applyJob(Long jobId);
    List<ApplicationResponse> getMyApplications();
    List<ApplicantResponse> getApplicantsByJob(Long jobId);
    ApplicationResponse updateApplicationStatus(Long applicationId, UpdateApplicationStatusRequest request);
    ApplicationResponse finalDecision(Long applicationId, FinalDecisionRequest request);
}

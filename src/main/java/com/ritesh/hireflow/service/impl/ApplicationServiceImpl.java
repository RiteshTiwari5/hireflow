package com.ritesh.hireflow.service.impl;

import com.ritesh.hireflow.dto.ApplicantResponse;
import com.ritesh.hireflow.dto.ApplicationResponse;
import com.ritesh.hireflow.dto.FinalDecisionRequest;
import com.ritesh.hireflow.dto.UpdateApplicationStatusRequest;
import com.ritesh.hireflow.entity.Application;
import com.ritesh.hireflow.entity.Job;
import com.ritesh.hireflow.entity.User;
import com.ritesh.hireflow.entity.enums.ApplicationStatus;
import com.ritesh.hireflow.exception.ResourceNotFoundException;
import com.ritesh.hireflow.repository.ApplicationRepository;
import com.ritesh.hireflow.repository.JobRepository;
import com.ritesh.hireflow.service.ApplicationService;
import com.ritesh.hireflow.service.EmailService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationServiceImpl implements ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final EmailService emailService;

    @Override
    public ApplicationResponse applyJob(Long jobId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User candidate = (User) authentication.getPrincipal();
        Job job= jobRepository.findById(jobId).orElseThrow(()-> new ResourceNotFoundException("Job Not Found"));
        if(applicationRepository.existsByCandidateAndJob(candidate, job)){
            throw new RuntimeException("You have already applied for this job");
        }
        Application application = Application.builder()
                .candidate(candidate)
                .job(job)
                .status(ApplicationStatus.APPLIED)
                .appliedAt(LocalDateTime.now())
                .build();
        Application savedApplication = applicationRepository.save(application);
        log.info("Candidate {} applied for Job {}",
                candidate.getEmail(),
                job.getTitle());
        try {
            emailService.sendApplicationReceivedEmail(
                    candidate.getEmail(),
                    candidate.getFullName(),
                    job.getTitle()
            );
            log.info("Application received email sent to {}",
                    candidate.getEmail());
        } catch (Exception e) {
            log.error("Failed to send application received email", e);
        }
        return ApplicationResponse.builder()
                .id(savedApplication.getId())
                .jobId(job.getId())
                .jobTitle(job.getTitle())
                .company(job.getCompany())
                .status(savedApplication.getStatus())
                .appliedAt(savedApplication.getAppliedAt())
                .build();
    }
    @Override
    public List<ApplicationResponse> getMyApplications(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User candidate = (User) authentication.getPrincipal();
        List<Application> applications = applicationRepository.findByCandidate(candidate);
        return applications.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ApplicationResponse mapToResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .company(application.getJob().getCompany())
                .status(application.getStatus())
                .appliedAt(application.getAppliedAt())
                .build();
    }
    @Override
    public List<ApplicantResponse> getApplicantsByJob(Long jobId) {
        Job job= jobRepository.findById(jobId).orElseThrow(()-> new ResourceNotFoundException("Job Not Found"));
        List<Application> applications = applicationRepository.findByJob(job);
        return applications.stream()
                .map(application-> ApplicantResponse.builder()
                        .applicantId(application.getId())
                        .candidateId(application.getCandidate().getId())
                        .candidateName(application.getCandidate().getFullName())
                        .candidateEmail(application.getCandidate().getEmail())
                        .candidatePhone(application.getCandidate().getPhone())
                        .status(application.getStatus())
                        .appliedAt(application.getAppliedAt())
                        .build())
                .toList();
    }
    @Override
    public ApplicationResponse updateApplicationStatus(Long applicationId,
                                                       UpdateApplicationStatusRequest request) {

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application Not Found"));

        ApplicationStatus currentStatus = application.getStatus();
        ApplicationStatus newStatus = request.getStatus();

        // These statuses belong to other APIs
        if (newStatus == ApplicationStatus.INTERVIEW_SCHEDULED ||
                newStatus == ApplicationStatus.INTERVIEW_COMPLETED ||
                newStatus == ApplicationStatus.SELECTED) {

            throw new RuntimeException(
                    "This status cannot be updated from this API. Use the appropriate API."
            );
        }

        // Prevent updating after final decision
        if (currentStatus == ApplicationStatus.SELECTED ||
                currentStatus == ApplicationStatus.REJECTED) {

            throw new RuntimeException(
                    "Application has already reached its final state."
            );
        }

        // Candidate can only be shortlisted from APPLIED state
        if (newStatus == ApplicationStatus.SHORTLISTED &&
                currentStatus != ApplicationStatus.APPLIED) {

            throw new RuntimeException(
                    "Only APPLIED candidates can be shortlisted."
            );
        }

        // Reject after interview should go through Final Decision API
        if (newStatus == ApplicationStatus.REJECTED &&
                currentStatus == ApplicationStatus.INTERVIEW_COMPLETED) {

            throw new RuntimeException(
                    "Use Final Decision API to reject a candidate after interview completion."
            );
        }

        application.setStatus(newStatus);
        Application savedApplication = applicationRepository.save(application);
        log.info("Application {} status updated from {} to {}",
                application.getId(),
                currentStatus,
                newStatus);

        // Send shortlisted mail
        if (newStatus == ApplicationStatus.SHORTLISTED) {
            try {
                emailService.sendShortlistedEmail(
                        application.getCandidate().getEmail(),
                        application.getCandidate().getFullName(),
                        application.getJob().getTitle()
                );
                log.info("Shortlisted email sent to {}",
                        application.getCandidate().getEmail());
            } catch (Exception e) {
                log.error("Failed to send shortlisted email", e);
            }
        }

        // Reject before interview
        if (newStatus == ApplicationStatus.REJECTED) {
            try {
                emailService.sendApplicationRejectedEmail(
                        application.getCandidate().getEmail(),
                        application.getCandidate().getFullName(),
                        application.getJob().getTitle()
                );
                log.info("Application rejection email sent to {}",
                        application.getCandidate().getEmail());
            } catch (Exception e) {
                log.error("Failed to send rejection email", e);
            }
        }

        return mapToResponse(savedApplication);
    }
    @Override
    public ApplicationResponse finalDecision(Long applicationId, FinalDecisionRequest request){
        Application application= applicationRepository.findById(applicationId).orElseThrow(()-> new ResourceNotFoundException("Application Not Found"));
        if (application.getStatus() == ApplicationStatus.SELECTED ||
                application.getStatus() == ApplicationStatus.REJECTED) {

            throw new RuntimeException("Final decision has already been taken.");
        }
        if(application.getStatus()!=ApplicationStatus.INTERVIEW_COMPLETED){
            throw new RuntimeException("Final Decision can only be taken after Interview completion!");
        }
        if(request.getStatus()!=ApplicationStatus.SELECTED && request.getStatus()!=ApplicationStatus.REJECTED){
            throw new RuntimeException("Invalid Application Status");
        }
        application.setStatus(request.getStatus());
        Application savedApplication = applicationRepository.save(application);
        log.info("Final decision {} recorded for Application {}",
                request.getStatus(),
                savedApplication.getId());
        try {
            if(request.getStatus()==ApplicationStatus.SELECTED){
                emailService.sendSelectedEmail(
                        application.getCandidate().getEmail(),
                        application.getCandidate().getFullName(),
                        application.getJob().getTitle()
                );
                log.info("Selection email sent to {}",
                        application.getCandidate().getEmail());
            }else{
                emailService.sendInterviewRejectedEmail(
                        application.getCandidate().getEmail(),
                        application.getCandidate().getFullName(),
                        application.getJob().getTitle()
                );
                log.info("Final rejection email sent to {}",
                        application.getCandidate().getEmail());
            }
        }catch (Exception e){
            if (request.getStatus() == ApplicationStatus.SELECTED) {
                log.error("Failed to send selected email", e);
            } else {
                log.error("Failed to send interview rejection email", e);
            }
        }
        return mapToResponse(savedApplication);
    }
}

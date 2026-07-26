package com.ritesh.hireflow.service.impl;

import com.ritesh.hireflow.dto.InterviewResponse;
import com.ritesh.hireflow.dto.ScheduleInterviewRequest;
import com.ritesh.hireflow.dto.UpdateInterviewStatusRequest;
import com.ritesh.hireflow.entity.Application;
import com.ritesh.hireflow.entity.Interview;
import com.ritesh.hireflow.entity.User;
import com.ritesh.hireflow.entity.enums.ApplicationStatus;
import com.ritesh.hireflow.entity.enums.InterviewStatus;
import com.ritesh.hireflow.exception.ResourceNotFoundException;
import com.ritesh.hireflow.repository.ApplicationRepository;
import com.ritesh.hireflow.repository.InterviewRepository;
import com.ritesh.hireflow.service.EmailService;
import com.ritesh.hireflow.service.InterviewService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class InterviewServiceImpl implements InterviewService {
    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final EmailService emailService;
    @Override
    public InterviewResponse scheduleInterview(ScheduleInterviewRequest request) {

        Application application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found!"));

        if (application.getStatus() != ApplicationStatus.SHORTLISTED) {
            throw new RuntimeException(
                    "Interview can only be scheduled for shortlisted candidates."
            );
        }

        Interview existingInterview = interviewRepository
                .findByApplication(application)
                .orElse(null);

        Interview savedInterview;

        // Existing interview found
        if (existingInterview != null) {

            // Already active/completed
            if (existingInterview.getStatus() != InterviewStatus.CANCELLED) {
                throw new RuntimeException(
                        "Interview has already been scheduled for this application."
                );
            }

            // Reschedule cancelled interview
            existingInterview.setInterviewDate(request.getInterviewDate());
            existingInterview.setInterviewTime(request.getInterviewTime());
            existingInterview.setMode(request.getMode());
            existingInterview.setLocationOrMeetingLink(request.getLocationOrMeetingLink());
            existingInterview.setStatus(InterviewStatus.SCHEDULED);

            savedInterview = interviewRepository.save(existingInterview);
            log.info("Interview rescheduled for Application {}",
                    application.getId());

        } else {

            // First time scheduling
            Interview interview = Interview.builder()
                    .application(application)
                    .interviewDate(request.getInterviewDate())
                    .interviewTime(request.getInterviewTime())
                    .mode(request.getMode())
                    .locationOrMeetingLink(request.getLocationOrMeetingLink())
                    .status(InterviewStatus.SCHEDULED)
                    .createdAt(LocalDateTime.now())
                    .build();

            savedInterview = interviewRepository.save(interview);
            log.info("Interview scheduled for Application {}",
                    application.getId());

        }

        // Update application status
        application.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
        applicationRepository.save(application);

        // Send email
        try {
            emailService.sendInterviewScheduledEmail(
                    application.getCandidate().getEmail(),
                    application.getCandidate().getFullName(),
                    application.getJob().getTitle(),
                    savedInterview
            );
            log.info("Interview schedule email sent to {}",
                    application.getCandidate().getEmail());
        } catch (Exception e) {
            log.error("Failed to send interview scheduled email", e);
        }

        return InterviewResponse.builder()
                .interviewId(savedInterview.getId())
                .applicationId(application.getId())
                .candidateName(application.getCandidate().getFullName())
                .jobTitle(application.getJob().getTitle())
                .interviewDate(savedInterview.getInterviewDate())
                .interviewTime(savedInterview.getInterviewTime())
                .mode(savedInterview.getMode())
                .locationOrMeetingLink(savedInterview.getLocationOrMeetingLink())
                .status(savedInterview.getStatus())
                .build();
    }

    @Override
    public InterviewResponse updateInterviewStatus(Long interviewId,
                                                   UpdateInterviewStatusRequest request) {

        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found!"));

        if (interview.getStatus() == InterviewStatus.COMPLETED) {
            throw new RuntimeException("Interview has already been completed.");
        }

        if (interview.getStatus() == InterviewStatus.CANCELLED) {
            throw new RuntimeException("Cancelled interview cannot be updated.");
        }

        if (request.getStatus() != InterviewStatus.COMPLETED &&
                request.getStatus() != InterviewStatus.CANCELLED) {

            throw new RuntimeException("Invalid interview status.");
        }

        Application application = interview.getApplication();
        interview.setStatus(request.getStatus());
        if (request.getStatus() == InterviewStatus.COMPLETED) {

            application.setStatus(ApplicationStatus.INTERVIEW_COMPLETED);

        } else if (request.getStatus() == InterviewStatus.CANCELLED) {

            application.setStatus(ApplicationStatus.SHORTLISTED);
        }

        Interview savedInterview = interviewRepository.save(interview);
        applicationRepository.save(application);
        log.info("Interview {} updated to {}",
                savedInterview.getId(),
                request.getStatus());

        if (request.getStatus() == InterviewStatus.CANCELLED) {
            try {
                emailService.sendInterviewCancelledEmail(
                        application.getCandidate().getEmail(),
                        application.getCandidate().getFullName(),
                        application.getJob().getTitle()
                );
                log.info("Interview cancellation email sent to {}",
                        application.getCandidate().getEmail());
            } catch (Exception e) {
                log.error("Failed to send interview cancelled email", e);
            }
        }

        return InterviewResponse.builder()
                .interviewId(savedInterview.getId())
                .applicationId(application.getId())
                .candidateName(application.getCandidate().getFullName())
                .jobTitle(application.getJob().getTitle())
                .interviewDate(savedInterview.getInterviewDate())
                .interviewTime(savedInterview.getInterviewTime())
                .mode(savedInterview.getMode())
                .locationOrMeetingLink(savedInterview.getLocationOrMeetingLink())
                .status(savedInterview.getStatus())
                .build();
    }
    private InterviewResponse mapToResponse(Interview interview){
        return InterviewResponse.builder()
                .interviewId(interview.getId())
                .applicationId(interview.getApplication().getId())
                .candidateName(interview.getApplication().getCandidate().getFullName())
                .jobTitle(interview.getApplication().getJob().getTitle())
                .interviewDate(interview.getInterviewDate())
                .interviewTime(interview.getInterviewTime())
                .mode(interview.getMode())
                .locationOrMeetingLink(interview.getLocationOrMeetingLink())
                .status(interview.getStatus())
                .build();
    }
    @Override
    public List<InterviewResponse> getAllInterviews(){
        return interviewRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Override
    public List<InterviewResponse> getMyInterviews(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User candidate = (User) authentication.getPrincipal();
        return interviewRepository.findByApplication_Candidate(candidate)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

}

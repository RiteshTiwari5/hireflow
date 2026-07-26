package com.ritesh.hireflow.service.impl;

import com.ritesh.hireflow.dto.DashboardResponse;
import com.ritesh.hireflow.entity.enums.ApplicationStatus;
import com.ritesh.hireflow.entity.enums.InterviewStatus;
import com.ritesh.hireflow.repository.ApplicationRepository;
import com.ritesh.hireflow.repository.InterviewRepository;
import com.ritesh.hireflow.repository.JobRepository;
import com.ritesh.hireflow.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    private final InterviewRepository interviewRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    @Override
    public DashboardResponse getDashboardStats(){
        return DashboardResponse.builder()
                .totalJobs(jobRepository.count())
                .totalApplications(applicationRepository.count())
                .shortlisted(applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED))
                .interviewScheduled(interviewRepository.countByStatus(InterviewStatus.SCHEDULED))
                .interviewCompleted(interviewRepository.countByStatus(InterviewStatus.COMPLETED))
                .selected(applicationRepository.countByStatus(ApplicationStatus.SELECTED))
                .rejected(applicationRepository.countByStatus(ApplicationStatus.REJECTED))
                .build();
    }
}

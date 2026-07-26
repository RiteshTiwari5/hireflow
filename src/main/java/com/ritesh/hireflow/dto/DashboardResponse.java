package com.ritesh.hireflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashboardResponse {
    private Long totalJobs;
    private Long totalApplications;
    private Long shortlisted;
    private Long interviewScheduled;
    private Long interviewCompleted;
    private Long selected;
    private Long rejected;
}

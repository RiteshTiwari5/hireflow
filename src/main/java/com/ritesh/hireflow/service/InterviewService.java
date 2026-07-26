package com.ritesh.hireflow.service;

import com.ritesh.hireflow.dto.InterviewResponse;
import com.ritesh.hireflow.dto.ScheduleInterviewRequest;
import com.ritesh.hireflow.dto.UpdateInterviewStatusRequest;

import java.util.List;

public interface InterviewService {
    InterviewResponse scheduleInterview(ScheduleInterviewRequest request);
    InterviewResponse updateInterviewStatus(Long interviewId, UpdateInterviewStatusRequest request);
    List<InterviewResponse> getAllInterviews();

    List<InterviewResponse> getMyInterviews();
}

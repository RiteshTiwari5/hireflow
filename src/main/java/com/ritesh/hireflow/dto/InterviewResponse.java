package com.ritesh.hireflow.dto;

import com.ritesh.hireflow.entity.enums.InterviewMode;
import com.ritesh.hireflow.entity.enums.InterviewStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewResponse {
    private Long interviewId;
    private Long applicationId;
    private String candidateName;
    private String jobTitle;
    private LocalDate interviewDate;
    private LocalTime interviewTime;
    private InterviewMode mode;
    private String locationOrMeetingLink;
    private InterviewStatus status;
}

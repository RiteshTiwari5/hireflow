package com.ritesh.hireflow.dto;

import com.ritesh.hireflow.entity.enums.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicantResponse {
    private Long applicantId;
    private Long candidateId;
    private String candidateName;
    private String candidateEmail;
    private String candidatePhone;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
}
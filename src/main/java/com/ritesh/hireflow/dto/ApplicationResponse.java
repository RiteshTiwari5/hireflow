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
public class ApplicationResponse {
    private Long id;   //Application Id
    private Long jobId;
    private String jobTitle;
    private String company;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
}

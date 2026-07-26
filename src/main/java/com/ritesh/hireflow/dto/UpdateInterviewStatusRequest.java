package com.ritesh.hireflow.dto;

import com.ritesh.hireflow.entity.enums.InterviewStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateInterviewStatusRequest {

    @NotNull(message = "Interview status is required")
    private InterviewStatus status;
}
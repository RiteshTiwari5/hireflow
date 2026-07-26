package com.ritesh.hireflow.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {
    private Long id;
    private String title;
    private String company;
    private String location;
    private String salary;
    private String description;
    private String experience;
    private String skills;
    private String jobType;
}

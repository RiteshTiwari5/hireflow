package com.ritesh.hireflow.entity;

import com.ritesh.hireflow.entity.enums.InterviewMode;
import com.ritesh.hireflow.entity.enums.InterviewStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name="interview")
public class Interview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne
    @JoinColumn(name="application_id",nullable=false)
    private Application application;
    private LocalDate interviewDate;
    private LocalTime interviewTime;
    @Enumerated(EnumType.STRING)
    private InterviewMode mode;
    private String locationOrMeetingLink;
    @Enumerated(EnumType.STRING)
    private InterviewStatus status;
    private LocalDateTime createdAt;
}

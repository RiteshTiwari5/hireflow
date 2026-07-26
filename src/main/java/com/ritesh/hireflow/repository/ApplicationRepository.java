package com.ritesh.hireflow.repository;

import com.ritesh.hireflow.entity.Application;
import com.ritesh.hireflow.entity.Job;
import com.ritesh.hireflow.entity.User;
import com.ritesh.hireflow.entity.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByCandidateAndJob(User candidate, Job job);
    List<Application> findByCandidate(User candidate);
    List<Application> findByJob(Job job);
    long count();
    long countByStatus(ApplicationStatus status);

}

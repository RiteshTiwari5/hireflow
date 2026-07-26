package com.ritesh.hireflow.repository;

import com.ritesh.hireflow.entity.Application;
import com.ritesh.hireflow.entity.Interview;
import com.ritesh.hireflow.entity.User;
import com.ritesh.hireflow.entity.enums.InterviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview,Long> {
    Optional<Interview> findByApplication(Application application);
    long countByStatus(InterviewStatus status);
    List<Interview> findAll();
    List<Interview> findByApplication_Candidate(User candidate);
}

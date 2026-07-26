package com.ritesh.hireflow.repository;

import com.ritesh.hireflow.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

public interface JobRepository extends JpaRepository<Job,Long> {
    @Override
    long count();
    Page<Job> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    Page<Job> findByCompanyContainingIgnoreCase(String company, Pageable pageable);

    Page<Job> findByLocationContainingIgnoreCase(String location, Pageable pageable);

    Page<Job> findByTitleContainingIgnoreCaseAndLocationContainingIgnoreCase(
            String title,
            String location,
            Pageable pageable
    );
}

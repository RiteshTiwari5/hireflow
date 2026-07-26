package com.ritesh.hireflow.service.impl;

import com.ritesh.hireflow.dto.JobRequest;
import com.ritesh.hireflow.dto.JobResponse;
import com.ritesh.hireflow.entity.Job;
import com.ritesh.hireflow.exception.ResourceNotFoundException;
import com.ritesh.hireflow.repository.JobRepository;
import com.ritesh.hireflow.service.JobService;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {
    private final JobRepository jobRepository;
    @Override
    public JobResponse createJob(JobRequest request ){
        Job job=Job.builder()
                .title(request.getTitle())
                .company(request.getCompany())
                .location(request.getLocation())
                .salary(request.getSalary())
                .description(request.getDescription())
                .experience(request.getExperience())
                .skills(request.getSkills())
                .jobType(request.getJobType())
                .build();
        job.setCreatedAt(LocalDateTime.now());
        Job savedJob=jobRepository.save(job);
        log.info("Job '{}' created successfully with ID {}",
                savedJob.getTitle(),
                savedJob.getId());
        return mapToResponse(savedJob);
    }

    @Override
    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private JobResponse mapToResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .company(job.getCompany())
                .location(job.getLocation())
                .salary(job.getSalary())
                .description(job.getDescription())
                .experience(job.getExperience())
                .skills(job.getSkills())
                .jobType(job.getJobType())
                .build();
    }

    @Override
    public JobResponse getJobById(Long id) {

        Job job=jobRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Job Not Found!"));
        return mapToResponse(job);
    }

    @Override
    public JobResponse updateJob(Long id,JobRequest jobRequest) {
        Job job=jobRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Job Not Found!"));
        job.setTitle(jobRequest.getTitle());
        job.setCompany(jobRequest.getCompany());
        job.setLocation(jobRequest.getLocation());
        job.setSalary(jobRequest.getSalary());
        job.setDescription(jobRequest.getDescription());
        job.setExperience(jobRequest.getExperience());
        job.setSkills(jobRequest.getSkills());
        job.setJobType(jobRequest.getJobType());
        Job updatedJob=jobRepository.save(job);
        log.info("Job {} updated",
                job.getId());
        return mapToResponse(updatedJob);
    }
    @Override
    public void deleteJobById(Long id) {
        Job job=jobRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Job Not Found!"));
        jobRepository.delete(job);
        log.info("Job {} deleted",
                job.getId());
    }
    @Override
    public Page<JobResponse> getJobs(String title, String location, int page, int size, String sortBy, String direction){
        Sort sort=direction.equalsIgnoreCase("DESC")
                ?Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable= PageRequest.of(page,size,sort);
        Page<Job> jobs;
        if(title!=null && !title.isBlank() && location!=null && !location.isBlank()){
            jobs=jobRepository.findByTitleContainingIgnoreCaseAndLocationContainingIgnoreCase(
                    title,location,pageable);
        }
        else if(title!=null && !title.isBlank()){
            jobs=jobRepository.findByTitleContainingIgnoreCase(title,pageable);
        }
        else if(location!=null && !location.isBlank()){
            jobs=jobRepository.findByLocationContainingIgnoreCase(location,pageable);
        }
        else{
            jobs=jobRepository.findAll(pageable);
        }
        return jobs.map(this::mapToResponse);
    }
}

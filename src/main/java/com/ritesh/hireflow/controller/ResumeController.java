package com.ritesh.hireflow.controller;

import com.ritesh.hireflow.entity.User;
import com.ritesh.hireflow.entity.enums.Role;
import com.ritesh.hireflow.exception.ResourceNotFoundException;
import com.ritesh.hireflow.repository.UserRepository;
import com.ritesh.hireflow.service.ResumeService;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.core.io.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
public class ResumeController {
    private final ResumeService resumeService;
    private final UserRepository userRepository;
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> uploadResume(
            @Parameter(description = "Resume file")
            @RequestPart("file") MultipartFile file,
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));

        if (user.getRole() != Role.CANDIDATE) {
            throw new RuntimeException("Only candidates can upload resumes.");
        }

        String resumeUrl = resumeService.uploadResume(file);
        user.setResumeUrl(resumeUrl);
        userRepository.save(user);

        return ResponseEntity.ok("Resume uploaded successfully");
    }
    @GetMapping("/download/{userId}")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long userId)
            throws MalformedURLException {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found!"));

        if (user.getResumeUrl() == null) {
            throw new ResourceNotFoundException("Resume not uploaded.");
        }

        Path path = Paths.get(user.getResumeUrl());

        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            throw new ResourceNotFoundException("Resume file not found.");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
    @GetMapping("/my")
    public ResponseEntity<Resource> downloadMyResume(Authentication authentication)
            throws MalformedURLException {

        User user = (User) authentication.getPrincipal();

        if (user.getRole() != Role.CANDIDATE) {
            throw new RuntimeException("Only candidates can download their own resume.");
        }

        if (user.getResumeUrl() == null) {
            throw new ResourceNotFoundException("Resume not uploaded.");
        }

        Path path = Paths.get(user.getResumeUrl());

        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            throw new ResourceNotFoundException("Resume file not found.");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}

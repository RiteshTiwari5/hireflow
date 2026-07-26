package com.ritesh.hireflow.controller;

import com.ritesh.hireflow.dto.InterviewResponse;
import com.ritesh.hireflow.dto.ScheduleInterviewRequest;
import com.ritesh.hireflow.dto.UpdateInterviewStatusRequest;
import com.ritesh.hireflow.entity.Interview;
import com.ritesh.hireflow.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/interviews")
@RequiredArgsConstructor
public class InterviewController {
    private final InterviewService interviewService;
    @PostMapping("/schedule")
    public ResponseEntity<InterviewResponse> scheduleInterview(@Valid @RequestBody ScheduleInterviewRequest request) {
        return ResponseEntity.ok(interviewService.scheduleInterview(request));
    }
    @PutMapping("{interviewId}/status")
    public ResponseEntity<InterviewResponse> updateInterviewStatus(@Valid @PathVariable Long interviewId, @RequestBody UpdateInterviewStatusRequest request) {
        return ResponseEntity.ok(interviewService.updateInterviewStatus(interviewId, request));
    }
    @GetMapping
    public ResponseEntity<List<InterviewResponse>> getAllInterviews() {
        return ResponseEntity.ok(interviewService.getAllInterviews());
    }
    @GetMapping("/my")
    public ResponseEntity<List<InterviewResponse>> getMyInterviews() {
        return ResponseEntity.ok(interviewService.getMyInterviews());
    }
}

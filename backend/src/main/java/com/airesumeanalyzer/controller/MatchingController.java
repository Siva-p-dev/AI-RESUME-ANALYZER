package com.airesumeanalyzer.controller;

import com.airesumeanalyzer.dto.AnalysisDtos.JobMatchRequest;
import com.airesumeanalyzer.dto.AnalysisDtos.JobMatchResponse;
import com.airesumeanalyzer.service.JobMatchingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matching")
public class MatchingController {

    private final JobMatchingService jobMatchingService;

    public MatchingController(JobMatchingService jobMatchingService) {
        this.jobMatchingService = jobMatchingService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<JobMatchResponse> matchJob(@Valid @RequestBody JobMatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobMatchingService.matchJob(request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<JobMatchResponse>> getHistory() {
        return ResponseEntity.ok(jobMatchingService.getHistory());
    }
}

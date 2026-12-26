package com.airesumeanalyzer.controller;

import com.airesumeanalyzer.dto.AnalysisDtos.AnalysisHistorySummary;
import com.airesumeanalyzer.dto.AnalysisDtos.AnalysisResponse;
import com.airesumeanalyzer.service.ResumeAnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private final ResumeAnalysisService analysisService;

    public AnalysisController(ResumeAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/resume/{resumeId}")
    public ResponseEntity<AnalysisResponse> analyzeResume(@PathVariable Long resumeId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(analysisService.analyzeResume(resumeId));
    }

    @GetMapping("/history")
    public ResponseEntity<List<AnalysisHistorySummary>> getHistory() {
        return ResponseEntity.ok(analysisService.getHistory());
    }

    @GetMapping("/{analysisId}")
    public ResponseEntity<AnalysisResponse> getAnalysis(@PathVariable Long analysisId) {
        return ResponseEntity.ok(analysisService.getAnalysis(analysisId));
    }

    @DeleteMapping("/{analysisId}")
    public ResponseEntity<Map<String, String>> deleteAnalysis(@PathVariable Long analysisId) {
        analysisService.deleteAnalysis(analysisId);
        return ResponseEntity.ok(Map.of("message", "Analysis report deleted successfully"));
    }
}

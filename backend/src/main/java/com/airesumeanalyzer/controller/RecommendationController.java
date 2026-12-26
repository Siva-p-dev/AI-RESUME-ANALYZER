package com.airesumeanalyzer.controller;

import com.airesumeanalyzer.dto.AnalysisDtos.RecommendedJobDto;
import com.airesumeanalyzer.dto.AnalysisDtos.SkillGapDto;
import com.airesumeanalyzer.service.ResumeAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final ResumeAnalysisService analysisService;

    public RecommendationController(ResumeAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<RecommendedJobDto>> getRecommendedJobs(
            @RequestParam(value = "analysisId", required = false) Long analysisId) {
        return ResponseEntity.ok(analysisService.getRecommendedJobs(analysisId));
    }

    @GetMapping("/skills")
    public ResponseEntity<List<SkillGapDto>> getSkillGaps(
            @RequestParam(value = "analysisId", required = false) Long analysisId) {
        return ResponseEntity.ok(analysisService.getSkillGaps(analysisId));
    }
}

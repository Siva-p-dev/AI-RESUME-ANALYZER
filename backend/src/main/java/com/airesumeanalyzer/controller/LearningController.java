package com.airesumeanalyzer.controller;

import com.airesumeanalyzer.dto.AnalysisDtos.RoadmapItemDto;
import com.airesumeanalyzer.dto.AnalysisDtos.SkillProgressUpdateRequest;
import com.airesumeanalyzer.service.LearningRoadmapService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/learning")
public class LearningController {

    private final LearningRoadmapService learningRoadmapService;

    public LearningController(LearningRoadmapService learningRoadmapService) {
        this.learningRoadmapService = learningRoadmapService;
    }

    @GetMapping("/roadmap")
    public ResponseEntity<List<RoadmapItemDto>> getRoadmap(
            @RequestParam(value = "analysisId", required = false) Long analysisId) {
        return ResponseEntity.ok(learningRoadmapService.getUserRoadmap(analysisId));
    }

    @PutMapping("/progress/{skillId}")
    public ResponseEntity<RoadmapItemDto> updateProgress(
            @PathVariable Long skillId,
            @Valid @RequestBody SkillProgressUpdateRequest request) {
        return ResponseEntity.ok(learningRoadmapService.updateSkillProgress(skillId, request.getStatus()));
    }
}

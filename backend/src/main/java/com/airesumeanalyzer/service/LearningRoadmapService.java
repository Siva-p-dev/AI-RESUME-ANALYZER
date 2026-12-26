package com.airesumeanalyzer.service;

import com.airesumeanalyzer.dto.AnalysisDtos.RoadmapItemDto;
import com.airesumeanalyzer.entity.LearningRoadmap;
import com.airesumeanalyzer.entity.ResumeAnalysis;
import com.airesumeanalyzer.entity.User;
import com.airesumeanalyzer.entity.UserSkillProgress;
import com.airesumeanalyzer.exception.ApiException;
import com.airesumeanalyzer.repository.LearningRoadmapRepository;
import com.airesumeanalyzer.repository.ResumeAnalysisRepository;
import com.airesumeanalyzer.repository.UserSkillProgressRepository;
import com.airesumeanalyzer.util.UserPrincipalUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class LearningRoadmapService {

    private static final Set<String> VALID_STATUSES = Set.of("NOT_STARTED", "LEARNING", "COMPLETED");

    private final LearningRoadmapRepository roadmapRepository;
    private final UserSkillProgressRepository progressRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final UserPrincipalUtil userPrincipalUtil;

    public LearningRoadmapService(LearningRoadmapRepository roadmapRepository,
                                  UserSkillProgressRepository progressRepository,
                                  ResumeAnalysisRepository analysisRepository,
                                  UserPrincipalUtil userPrincipalUtil) {
        this.roadmapRepository = roadmapRepository;
        this.progressRepository = progressRepository;
        this.analysisRepository = analysisRepository;
        this.userPrincipalUtil = userPrincipalUtil;
    }

    public List<RoadmapItemDto> getUserRoadmap(Long analysisId) {
        User user = userPrincipalUtil.getCurrentUser();
        List<LearningRoadmap> items;
        if (analysisId != null) {
            items = roadmapRepository.findByAnalysisIdOrderByLearningSequenceAsc(analysisId);
        } else {
            Optional<ResumeAnalysis> latest = analysisRepository.findTopByUserIdOrderByAnalyzedAtDesc(user.getId());
            if (latest.isEmpty()) return List.of();
            items = roadmapRepository.findByAnalysisIdOrderByLearningSequenceAsc(latest.get().getId());
        }

        Map<Long, String> progressMap = new HashMap<>();
        progressRepository.findByUserId(user.getId())
                .forEach(p -> progressMap.put(p.getRoadmapItem().getId(), p.getStatus()));

        return items.stream().map(item -> {
            RoadmapItemDto d = new RoadmapItemDto();
            d.setId(item.getId());
            d.setSkillName(item.getSkillName());
            d.setPriority(item.getPriority());
            d.setReason(item.getReason());
            d.setLearningSequence(item.getLearningSequence());
            d.setEstimatedHours(item.getEstimatedHours());
            d.setResourceSuggestion(item.getResourceSuggestion());
            d.setStatus(progressMap.getOrDefault(item.getId(), "NOT_STARTED"));
            return d;
        }).toList();
    }

    @Transactional
    public RoadmapItemDto updateSkillProgress(Long roadmapItemId, String status) {
        User user = userPrincipalUtil.getCurrentUser();
        String normalizedStatus = status.trim().toUpperCase().replace(" ", "_");
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Invalid status. Allowed values: NOT_STARTED, LEARNING, COMPLETED");
        }

        LearningRoadmap item = roadmapRepository.findByIdAndUserId(roadmapItemId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Roadmap item not found"));

        UserSkillProgress progress = progressRepository.findByUserIdAndRoadmapItemId(user.getId(), item.getId())
                .orElseGet(() -> {
                    UserSkillProgress p = new UserSkillProgress();
                    p.setUser(user);
                    p.setRoadmapItem(item);
                    p.setSkillName(item.getSkillName());
                    return p;
                });

        progress.setStatus(normalizedStatus);
        progressRepository.save(progress);

        RoadmapItemDto d = new RoadmapItemDto();
        d.setId(item.getId());
        d.setSkillName(item.getSkillName());
        d.setPriority(item.getPriority());
        d.setReason(item.getReason());
        d.setLearningSequence(item.getLearningSequence());
        d.setEstimatedHours(item.getEstimatedHours());
        d.setResourceSuggestion(item.getResourceSuggestion());
        d.setStatus(normalizedStatus);
        return d;
    }
}

package com.airesumeanalyzer.repository;

import com.airesumeanalyzer.entity.LearningRoadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LearningRoadmapRepository extends JpaRepository<LearningRoadmap, Long> {
    List<LearningRoadmap> findByAnalysisIdOrderByLearningSequenceAsc(Long analysisId);
    List<LearningRoadmap> findByUserIdOrderByLearningSequenceAsc(Long userId);
    Optional<LearningRoadmap> findByIdAndUserId(Long id, Long userId);
}

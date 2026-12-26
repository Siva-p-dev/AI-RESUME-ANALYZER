package com.airesumeanalyzer.repository;

import com.airesumeanalyzer.entity.SkillGapAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SkillGapAnalysisRepository extends JpaRepository<SkillGapAnalysis, Long> {
    List<SkillGapAnalysis> findByAnalysisId(Long analysisId);
}

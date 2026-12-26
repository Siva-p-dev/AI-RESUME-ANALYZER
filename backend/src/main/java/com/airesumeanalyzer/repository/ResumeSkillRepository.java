package com.airesumeanalyzer.repository;

import com.airesumeanalyzer.entity.ResumeSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResumeSkillRepository extends JpaRepository<ResumeSkill, Long> {
    List<ResumeSkill> findByAnalysisId(Long analysisId);
}

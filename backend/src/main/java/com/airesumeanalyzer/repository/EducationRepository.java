package com.airesumeanalyzer.repository;

import com.airesumeanalyzer.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EducationRepository extends JpaRepository<Education, Long> {
    List<Education> findByAnalysisId(Long analysisId);
}

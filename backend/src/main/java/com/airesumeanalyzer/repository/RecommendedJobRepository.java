package com.airesumeanalyzer.repository;

import com.airesumeanalyzer.entity.RecommendedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecommendedJobRepository extends JpaRepository<RecommendedJob, Long> {
    List<RecommendedJob> findByAnalysisId(Long analysisId);
}

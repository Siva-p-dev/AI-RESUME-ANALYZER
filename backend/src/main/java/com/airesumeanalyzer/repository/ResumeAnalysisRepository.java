package com.airesumeanalyzer.repository;

import com.airesumeanalyzer.entity.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {
    List<ResumeAnalysis> findByUserIdOrderByAnalyzedAtDesc(Long userId);
    Optional<ResumeAnalysis> findByIdAndUserId(Long id, Long userId);
    Optional<ResumeAnalysis> findTopByUserIdOrderByAnalyzedAtDesc(Long userId);
}

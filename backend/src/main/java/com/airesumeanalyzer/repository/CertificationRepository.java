package com.airesumeanalyzer.repository;

import com.airesumeanalyzer.entity.Certification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CertificationRepository extends JpaRepository<Certification, Long> {
    List<Certification> findByAnalysisId(Long analysisId);
}

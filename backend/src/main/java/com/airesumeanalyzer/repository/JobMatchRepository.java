package com.airesumeanalyzer.repository;

import com.airesumeanalyzer.entity.JobMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobMatchRepository extends JpaRepository<JobMatch, Long> {
    List<JobMatch> findByUserIdOrderByMatchedAtDesc(Long userId);
}

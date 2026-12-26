package com.airesumeanalyzer.repository;

import com.airesumeanalyzer.entity.UserSkillProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserSkillProgressRepository extends JpaRepository<UserSkillProgress, Long> {
    List<UserSkillProgress> findByUserId(Long userId);
    Optional<UserSkillProgress> findByUserIdAndRoadmapItemId(Long userId, Long roadmapItemId);
}

package com.airesumeanalyzer.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_skill_progress",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "roadmap_item_id"}))
public class UserSkillProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "roadmap_item_id", nullable = false)
    private LearningRoadmap roadmapItem;

    @Column(name = "skill_name", nullable = false, length = 150)
    private String skillName;

    @Column(nullable = false, length = 30)
    private String status = "NOT_STARTED";

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LearningRoadmap getRoadmapItem() { return roadmapItem; }
    public void setRoadmapItem(LearningRoadmap roadmapItem) { this.roadmapItem = roadmapItem; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}

package com.airesumeanalyzer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "learning_roadmaps")
public class LearningRoadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private ResumeAnalysis analysis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "skill_name", nullable = false, length = 150)
    private String skillName;

    @Column(nullable = false, length = 30)
    private String priority = "MEDIUM";

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "learning_sequence", nullable = false)
    private Integer learningSequence;

    @Column(name = "estimated_hours")
    private Integer estimatedHours = 10;

    @Column(name = "resource_suggestion", length = 300)
    private String resourceSuggestion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ResumeAnalysis getAnalysis() { return analysis; }
    public void setAnalysis(ResumeAnalysis analysis) { this.analysis = analysis; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Integer getLearningSequence() { return learningSequence; }
    public void setLearningSequence(Integer learningSequence) { this.learningSequence = learningSequence; }
    public Integer getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Integer estimatedHours) { this.estimatedHours = estimatedHours; }
    public String getResourceSuggestion() { return resourceSuggestion; }
    public void setResourceSuggestion(String resourceSuggestion) { this.resourceSuggestion = resourceSuggestion; }
}

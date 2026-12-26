package com.airesumeanalyzer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "skill_gap_analysis")
public class SkillGapAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private ResumeAnalysis analysis;

    @Column(name = "skill_name", nullable = false, length = 150)
    private String skillName;

    @Column(nullable = false, length = 30)
    private String priority = "MEDIUM";

    @Column(name = "current_level", length = 60)
    private String currentLevel = "None";

    @Column(name = "required_level", length = 60)
    private String requiredLevel = "Proficient";

    @Column(columnDefinition = "TEXT")
    private String reason;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ResumeAnalysis getAnalysis() { return analysis; }
    public void setAnalysis(ResumeAnalysis analysis) { this.analysis = analysis; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(String currentLevel) { this.currentLevel = currentLevel; }
    public String getRequiredLevel() { return requiredLevel; }
    public void setRequiredLevel(String requiredLevel) { this.requiredLevel = requiredLevel; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}

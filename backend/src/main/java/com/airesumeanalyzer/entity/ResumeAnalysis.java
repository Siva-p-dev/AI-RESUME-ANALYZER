package com.airesumeanalyzer.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resume_analysis")
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Column(name = "ats_score", nullable = false)
    private Integer atsScore;

    @Column(name = "quality_score", nullable = false)
    private Integer qualityScore;

    @Column(name = "ats_disclaimer", nullable = false, length = 500)
    private String atsDisclaimer;

    @Column(name = "detected_industry", nullable = false, length = 120)
    private String detectedIndustry;

    @Column(name = "candidate_name", length = 150)
    private String candidateName;

    @Column(name = "contact_info", length = 500)
    private String contactInfo;

    @Column(name = "professional_summary", columnDefinition = "TEXT")
    private String professionalSummary;

    @Column(name = "formatting_analysis", columnDefinition = "TEXT")
    private String formattingAnalysis;

    @Column(name = "strengths_json", columnDefinition = "JSON")
    private String strengthsJson;

    @Column(name = "weaknesses_json", columnDefinition = "JSON")
    private String weaknessesJson;

    @Column(name = "missing_keywords_json", columnDefinition = "JSON")
    private String missingKeywordsJson;

    @Column(name = "suggestions_json", columnDefinition = "JSON")
    private String suggestionsJson;

    @Column(name = "projects_json", columnDefinition = "JSON")
    private String projectsJson;

    @Column(name = "achievements_json", columnDefinition = "JSON")
    private String achievementsJson;

    @Column(name = "raw_ai_json", columnDefinition = "LONGTEXT")
    private String rawAiJson;

    @Column(name = "analyzed_at", nullable = false, updatable = false)
    private LocalDateTime analyzedAt;

    @PrePersist
    protected void onCreate() {
        this.analyzedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Resume getResume() { return resume; }
    public void setResume(Resume resume) { this.resume = resume; }
    public Integer getAtsScore() { return atsScore; }
    public void setAtsScore(Integer atsScore) { this.atsScore = atsScore; }
    public Integer getQualityScore() { return qualityScore; }
    public void setQualityScore(Integer qualityScore) { this.qualityScore = qualityScore; }
    public String getAtsDisclaimer() { return atsDisclaimer; }
    public void setAtsDisclaimer(String atsDisclaimer) { this.atsDisclaimer = atsDisclaimer; }
    public String getDetectedIndustry() { return detectedIndustry; }
    public void setDetectedIndustry(String detectedIndustry) { this.detectedIndustry = detectedIndustry; }
    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public String getProfessionalSummary() { return professionalSummary; }
    public void setProfessionalSummary(String professionalSummary) { this.professionalSummary = professionalSummary; }
    public String getFormattingAnalysis() { return formattingAnalysis; }
    public void setFormattingAnalysis(String formattingAnalysis) { this.formattingAnalysis = formattingAnalysis; }
    public String getStrengthsJson() { return strengthsJson; }
    public void setStrengthsJson(String strengthsJson) { this.strengthsJson = strengthsJson; }
    public String getWeaknessesJson() { return weaknessesJson; }
    public void setWeaknessesJson(String weaknessesJson) { this.weaknessesJson = weaknessesJson; }
    public String getMissingKeywordsJson() { return missingKeywordsJson; }
    public void setMissingKeywordsJson(String missingKeywordsJson) { this.missingKeywordsJson = missingKeywordsJson; }
    public String getSuggestionsJson() { return suggestionsJson; }
    public void setSuggestionsJson(String suggestionsJson) { this.suggestionsJson = suggestionsJson; }
    public String getProjectsJson() { return projectsJson; }
    public void setProjectsJson(String projectsJson) { this.projectsJson = projectsJson; }
    public String getAchievementsJson() { return achievementsJson; }
    public void setAchievementsJson(String achievementsJson) { this.achievementsJson = achievementsJson; }
    public String getRawAiJson() { return rawAiJson; }
    public void setRawAiJson(String rawAiJson) { this.rawAiJson = rawAiJson; }
    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
}

package com.airesumeanalyzer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "recommended_jobs")
public class RecommendedJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private ResumeAnalysis analysis;

    @Column(name = "job_title", nullable = false, length = 200)
    private String jobTitle;

    @Column(nullable = false, length = 120)
    private String industry;

    @Column(name = "match_reason", columnDefinition = "TEXT")
    private String matchReason;

    @Column(name = "matching_skills_json", columnDefinition = "JSON")
    private String matchingSkillsJson;

    @Column(name = "missing_skills_json", columnDefinition = "JSON")
    private String missingSkillsJson;

    @Column(name = "required_qualifications_json", columnDefinition = "JSON")
    private String requiredQualificationsJson;

    @Column(name = "suggested_skills_json", columnDefinition = "JSON")
    private String suggestedSkillsJson;

    @Column(name = "regulated_profession", nullable = false)
    private Boolean regulatedProfession = false;

    @Column(name = "license_status")
    private String licenseStatus;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ResumeAnalysis getAnalysis() { return analysis; }
    public void setAnalysis(ResumeAnalysis analysis) { this.analysis = analysis; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getMatchReason() { return matchReason; }
    public void setMatchReason(String matchReason) { this.matchReason = matchReason; }
    public String getMatchingSkillsJson() { return matchingSkillsJson; }
    public void setMatchingSkillsJson(String matchingSkillsJson) { this.matchingSkillsJson = matchingSkillsJson; }
    public String getMissingSkillsJson() { return missingSkillsJson; }
    public void setMissingSkillsJson(String missingSkillsJson) { this.missingSkillsJson = missingSkillsJson; }
    public String getRequiredQualificationsJson() { return requiredQualificationsJson; }
    public void setRequiredQualificationsJson(String requiredQualificationsJson) { this.requiredQualificationsJson = requiredQualificationsJson; }
    public String getSuggestedSkillsJson() { return suggestedSkillsJson; }
    public void setSuggestedSkillsJson(String suggestedSkillsJson) { this.suggestedSkillsJson = suggestedSkillsJson; }
    public Boolean getRegulatedProfession() { return regulatedProfession; }
    public void setRegulatedProfession(Boolean regulatedProfession) { this.regulatedProfession = regulatedProfession; }
    public String getLicenseStatus() { return licenseStatus; }
    public void setLicenseStatus(String licenseStatus) { this.licenseStatus = licenseStatus; }
}

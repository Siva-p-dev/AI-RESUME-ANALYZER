package com.airesumeanalyzer.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_matches")
public class JobMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Column(name = "job_title", length = 200)
    private String jobTitle;

    @Column(name = "job_description", nullable = false, columnDefinition = "LONGTEXT")
    private String jobDescription;

    @Column(name = "overall_match_percentage", nullable = false)
    private Double overallMatchPercentage;

    @Column(name = "tfidf_similarity", nullable = false)
    private Double tfidfSimilarity;

    @Column(name = "cosine_similarity", nullable = false)
    private Double cosineSimilarity;

    @Column(name = "semantic_similarity", nullable = false)
    private Double semanticSimilarity;

    @Column(name = "skill_match_score", nullable = false)
    private Double skillMatchScore;

    @Column(name = "education_match_score", nullable = false)
    private Double educationMatchScore;

    @Column(name = "experience_match_score", nullable = false)
    private Double experienceMatchScore;

    @Column(name = "mandatory_qualifications_met", nullable = false)
    private Boolean mandatoryQualificationsMet = true;

    @Column(name = "missing_mandatory_json", columnDefinition = "JSON")
    private String missingMandatoryJson;

    @Column(name = "matching_skills_json", columnDefinition = "JSON")
    private String matchingSkillsJson;

    @Column(name = "missing_preferred_json", columnDefinition = "JSON")
    private String missingPreferredJson;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "matched_at", nullable = false, updatable = false)
    private LocalDateTime matchedAt;

    @PrePersist
    protected void onCreate() {
        this.matchedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Resume getResume() { return resume; }
    public void setResume(Resume resume) { this.resume = resume; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public Double getOverallMatchPercentage() { return overallMatchPercentage; }
    public void setOverallMatchPercentage(Double overallMatchPercentage) { this.overallMatchPercentage = overallMatchPercentage; }
    public Double getTfidfSimilarity() { return tfidfSimilarity; }
    public void setTfidfSimilarity(Double tfidfSimilarity) { this.tfidfSimilarity = tfidfSimilarity; }
    public Double getCosineSimilarity() { return cosineSimilarity; }
    public void setCosineSimilarity(Double cosineSimilarity) { this.cosineSimilarity = cosineSimilarity; }
    public Double getSemanticSimilarity() { return semanticSimilarity; }
    public void setSemanticSimilarity(Double semanticSimilarity) { this.semanticSimilarity = semanticSimilarity; }
    public Double getSkillMatchScore() { return skillMatchScore; }
    public void setSkillMatchScore(Double skillMatchScore) { this.skillMatchScore = skillMatchScore; }
    public Double getEducationMatchScore() { return educationMatchScore; }
    public void setEducationMatchScore(Double educationMatchScore) { this.educationMatchScore = educationMatchScore; }
    public Double getExperienceMatchScore() { return experienceMatchScore; }
    public void setExperienceMatchScore(Double experienceMatchScore) { this.experienceMatchScore = experienceMatchScore; }
    public Boolean getMandatoryQualificationsMet() { return mandatoryQualificationsMet; }
    public void setMandatoryQualificationsMet(Boolean mandatoryQualificationsMet) { this.mandatoryQualificationsMet = mandatoryQualificationsMet; }
    public String getMissingMandatoryJson() { return missingMandatoryJson; }
    public void setMissingMandatoryJson(String missingMandatoryJson) { this.missingMandatoryJson = missingMandatoryJson; }
    public String getMatchingSkillsJson() { return matchingSkillsJson; }
    public void setMatchingSkillsJson(String matchingSkillsJson) { this.matchingSkillsJson = matchingSkillsJson; }
    public String getMissingPreferredJson() { return missingPreferredJson; }
    public void setMissingPreferredJson(String missingPreferredJson) { this.missingPreferredJson = missingPreferredJson; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public LocalDateTime getMatchedAt() { return matchedAt; }
}

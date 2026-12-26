package com.airesumeanalyzer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public class AnalysisDtos {

    public static class SkillDto {
        private Long id;
        private String skillName;
        private String category;
        private String proficiencyLevel;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getSkillName() { return skillName; }
        public void setSkillName(String skillName) { this.skillName = skillName; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getProficiencyLevel() { return proficiencyLevel; }
        public void setProficiencyLevel(String proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }
    }

    public static class EducationDto {
        private Long id;
        private String degree;
        private String institution;
        private String fieldOfStudy;
        private String graduationYear;
        private String grade;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getDegree() { return degree; }
        public void setDegree(String degree) { this.degree = degree; }
        public String getInstitution() { return institution; }
        public void setInstitution(String institution) { this.institution = institution; }
        public String getFieldOfStudy() { return fieldOfStudy; }
        public void setFieldOfStudy(String fieldOfStudy) { this.fieldOfStudy = fieldOfStudy; }
        public String getGraduationYear() { return graduationYear; }
        public void setGraduationYear(String graduationYear) { this.graduationYear = graduationYear; }
        public String getGrade() { return grade; }
        public void setGrade(String grade) { this.grade = grade; }
    }

    public static class ExperienceDto {
        private Long id;
        private String jobTitle;
        private String company;
        private String duration;
        private String description;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class CertificationDto {
        private Long id;
        private String certificationName;
        private String issuingOrganization;
        private String issueYear;
        private Boolean isLicense;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getCertificationName() { return certificationName; }
        public void setCertificationName(String certificationName) { this.certificationName = certificationName; }
        public String getIssuingOrganization() { return issuingOrganization; }
        public void setIssuingOrganization(String issuingOrganization) { this.issuingOrganization = issuingOrganization; }
        public String getIssueYear() { return issueYear; }
        public void setIssueYear(String issueYear) { this.issueYear = issueYear; }
        public Boolean getIsLicense() { return isLicense; }
        public void setIsLicense(Boolean isLicense) { this.isLicense = isLicense; }
    }

    public static class RecommendedJobDto {
        private Long id;
        private String jobTitle;
        private String industry;
        private String matchReason;
        private List<String> matchingSkills;
        private List<String> missingSkills;
        private List<String> requiredQualifications;
        private List<String> suggestedSkills;
        private Boolean regulatedProfession;
        private String licenseStatus;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
        public String getIndustry() { return industry; }
        public void setIndustry(String industry) { this.industry = industry; }
        public String getMatchReason() { return matchReason; }
        public void setMatchReason(String matchReason) { this.matchReason = matchReason; }
        public List<String> getMatchingSkills() { return matchingSkills; }
        public void setMatchingSkills(List<String> matchingSkills) { this.matchingSkills = matchingSkills; }
        public List<String> getMissingSkills() { return missingSkills; }
        public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }
        public List<String> getRequiredQualifications() { return requiredQualifications; }
        public void setRequiredQualifications(List<String> requiredQualifications) { this.requiredQualifications = requiredQualifications; }
        public List<String> getSuggestedSkills() { return suggestedSkills; }
        public void setSuggestedSkills(List<String> suggestedSkills) { this.suggestedSkills = suggestedSkills; }
        public Boolean getRegulatedProfession() { return regulatedProfession; }
        public void setRegulatedProfession(Boolean regulatedProfession) { this.regulatedProfession = regulatedProfession; }
        public String getLicenseStatus() { return licenseStatus; }
        public void setLicenseStatus(String licenseStatus) { this.licenseStatus = licenseStatus; }
    }

    public static class SkillGapDto {
        private Long id;
        private String skillName;
        private String priority;
        private String currentLevel;
        private String requiredLevel;
        private String reason;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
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

    public static class RoadmapItemDto {
        private Long id;
        private String skillName;
        private String priority;
        private String reason;
        private Integer learningSequence;
        private Integer estimatedHours;
        private String resourceSuggestion;
        private String status;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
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
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class AnalysisResponse {
        private Long id;
        private Long resumeId;
        private String resumeName;
        private Integer atsScore;
        private Integer qualityScore;
        private String atsDisclaimer;
        private String detectedIndustry;
        private String candidateName;
        private String contactInfo;
        private String professionalSummary;
        private String formattingAnalysis;
        private List<String> strengths;
        private List<String> weaknesses;
        private List<String> missingKeywords;
        private List<String> suggestions;
        private List<String> projects;
        private List<String> achievements;
        private List<SkillDto> skills;
        private List<EducationDto> education;
        private List<ExperienceDto> experience;
        private List<CertificationDto> certifications;
        private List<RecommendedJobDto> recommendedJobs;
        private List<SkillGapDto> skillGaps;
        private List<RoadmapItemDto> learningRoadmap;
        private LocalDateTime analyzedAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getResumeId() { return resumeId; }
        public void setResumeId(Long resumeId) { this.resumeId = resumeId; }
        public String getResumeName() { return resumeName; }
        public void setResumeName(String resumeName) { this.resumeName = resumeName; }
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
        public List<String> getStrengths() { return strengths; }
        public void setStrengths(List<String> strengths) { this.strengths = strengths; }
        public List<String> getWeaknesses() { return weaknesses; }
        public void setWeaknesses(List<String> weaknesses) { this.weaknesses = weaknesses; }
        public List<String> getMissingKeywords() { return missingKeywords; }
        public void setMissingKeywords(List<String> missingKeywords) { this.missingKeywords = missingKeywords; }
        public List<String> getSuggestions() { return suggestions; }
        public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }
        public List<String> getProjects() { return projects; }
        public void setProjects(List<String> projects) { this.projects = projects; }
        public List<String> getAchievements() { return achievements; }
        public void setAchievements(List<String> achievements) { this.achievements = achievements; }
        public List<SkillDto> getSkills() { return skills; }
        public void setSkills(List<SkillDto> skills) { this.skills = skills; }
        public List<EducationDto> getEducation() { return education; }
        public void setEducation(List<EducationDto> education) { this.education = education; }
        public List<ExperienceDto> getExperience() { return experience; }
        public void setExperience(List<ExperienceDto> experience) { this.experience = experience; }
        public List<CertificationDto> getCertifications() { return certifications; }
        public void setCertifications(List<CertificationDto> certifications) { this.certifications = certifications; }
        public List<RecommendedJobDto> getRecommendedJobs() { return recommendedJobs; }
        public void setRecommendedJobs(List<RecommendedJobDto> recommendedJobs) { this.recommendedJobs = recommendedJobs; }
        public List<SkillGapDto> getSkillGaps() { return skillGaps; }
        public void setSkillGaps(List<SkillGapDto> skillGaps) { this.skillGaps = skillGaps; }
        public List<RoadmapItemDto> getLearningRoadmap() { return learningRoadmap; }
        public void setLearningRoadmap(List<RoadmapItemDto> learningRoadmap) { this.learningRoadmap = learningRoadmap; }
        public LocalDateTime getAnalyzedAt() { return analyzedAt; }
        public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }
    }

    public static class AnalysisHistorySummary {
        private Long id;
        private Long resumeId;
        private String resumeName;
        private Integer atsScore;
        private Integer qualityScore;
        private String detectedIndustry;
        private List<String> recommendedJobTitles;
        private List<String> missingSkills;
        private LocalDateTime analyzedAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getResumeId() { return resumeId; }
        public void setResumeId(Long resumeId) { this.resumeId = resumeId; }
        public String getResumeName() { return resumeName; }
        public void setResumeName(String resumeName) { this.resumeName = resumeName; }
        public Integer getAtsScore() { return atsScore; }
        public void setAtsScore(Integer atsScore) { this.atsScore = atsScore; }
        public Integer getQualityScore() { return qualityScore; }
        public void setQualityScore(Integer qualityScore) { this.qualityScore = qualityScore; }
        public String getDetectedIndustry() { return detectedIndustry; }
        public void setDetectedIndustry(String detectedIndustry) { this.detectedIndustry = detectedIndustry; }
        public List<String> getRecommendedJobTitles() { return recommendedJobTitles; }
        public void setRecommendedJobTitles(List<String> recommendedJobTitles) { this.recommendedJobTitles = recommendedJobTitles; }
        public List<String> getMissingSkills() { return missingSkills; }
        public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }
        public LocalDateTime getAnalyzedAt() { return analyzedAt; }
        public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }
    }

    public static class JobMatchRequest {
        @NotNull(message = "Resume ID is required")
        private Long resumeId;

        private String jobTitle;

        @NotBlank(message = "Job description is required")
        private String jobDescription;

        public Long getResumeId() { return resumeId; }
        public void setResumeId(Long resumeId) { this.resumeId = resumeId; }
        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
        public String getJobDescription() { return jobDescription; }
        public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    }

    public static class JobMatchResponse {
        private Long id;
        private Long resumeId;
        private String resumeName;
        private String jobTitle;
        private String jobDescription;
        private Double overallMatchPercentage;
        private Double tfidfSimilarity;
        private Double cosineSimilarity;
        private Double semanticSimilarity;
        private Double skillMatchScore;
        private Double educationMatchScore;
        private Double experienceMatchScore;
        private Boolean mandatoryQualificationsMet;
        private List<String> missingMandatoryQualifications;
        private List<String> matchingSkills;
        private List<String> missingPreferredSkills;
        private String explanation;
        private LocalDateTime matchedAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getResumeId() { return resumeId; }
        public void setResumeId(Long resumeId) { this.resumeId = resumeId; }
        public String getResumeName() { return resumeName; }
        public void setResumeName(String resumeName) { this.resumeName = resumeName; }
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
        public List<String> getMissingMandatoryQualifications() { return missingMandatoryQualifications; }
        public void setMissingMandatoryQualifications(List<String> missingMandatoryQualifications) { this.missingMandatoryQualifications = missingMandatoryQualifications; }
        public List<String> getMatchingSkills() { return matchingSkills; }
        public void setMatchingSkills(List<String> matchingSkills) { this.matchingSkills = matchingSkills; }
        public List<String> getMissingPreferredSkills() { return missingPreferredSkills; }
        public void setMissingPreferredSkills(List<String> missingPreferredSkills) { this.missingPreferredSkills = missingPreferredSkills; }
        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }
        public LocalDateTime getMatchedAt() { return matchedAt; }
        public void setMatchedAt(LocalDateTime matchedAt) { this.matchedAt = matchedAt; }
    }

    public static class SkillProgressUpdateRequest {
        @NotBlank(message = "Status is required")
        private String status;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}

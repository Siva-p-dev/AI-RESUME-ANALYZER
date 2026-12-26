package com.airesumeanalyzer.service;

import com.airesumeanalyzer.dto.AnalysisDtos.*;
import com.airesumeanalyzer.entity.*;
import com.airesumeanalyzer.exception.ApiException;
import com.airesumeanalyzer.repository.*;
import com.airesumeanalyzer.util.UserPrincipalUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ResumeAnalysisService {

    private static final String ATS_DISCLAIMER =
            "Note: This ATS-style compatibility score is an automated estimate based on keyword, structure, and role alignment. It is not a guarantee of shortlisting or selection by employers.";

    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final ResumeSkillRepository skillRepository;
    private final EducationRepository educationRepository;
    private final ExperienceRepository experienceRepository;
    private final CertificationRepository certificationRepository;
    private final RecommendedJobRepository recommendedJobRepository;
    private final SkillGapAnalysisRepository skillGapRepository;
    private final LearningRoadmapRepository roadmapRepository;
    private final UserSkillProgressRepository progressRepository;
    private final GeminiClientService geminiClientService;
    private final UserPrincipalUtil userPrincipalUtil;
    private final ObjectMapper objectMapper;

    public ResumeAnalysisService(
            ResumeRepository resumeRepository,
            ResumeAnalysisRepository analysisRepository,
            ResumeSkillRepository skillRepository,
            EducationRepository educationRepository,
            ExperienceRepository experienceRepository,
            CertificationRepository certificationRepository,
            RecommendedJobRepository recommendedJobRepository,
            SkillGapAnalysisRepository skillGapRepository,
            LearningRoadmapRepository roadmapRepository,
            UserSkillProgressRepository progressRepository,
            GeminiClientService geminiClientService,
            UserPrincipalUtil userPrincipalUtil,
            ObjectMapper objectMapper) {
        this.resumeRepository = resumeRepository;
        this.analysisRepository = analysisRepository;
        this.skillRepository = skillRepository;
        this.educationRepository = educationRepository;
        this.experienceRepository = experienceRepository;
        this.certificationRepository = certificationRepository;
        this.recommendedJobRepository = recommendedJobRepository;
        this.skillGapRepository = skillGapRepository;
        this.roadmapRepository = roadmapRepository;
        this.progressRepository = progressRepository;
        this.geminiClientService = geminiClientService;
        this.userPrincipalUtil = userPrincipalUtil;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AnalysisResponse analyzeResume(Long resumeId) {
        User user = userPrincipalUtil.getCurrentUser();
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resume not found"));

        if (resume.getExtractedText() == null || resume.getExtractedText().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Resume has no extracted text to analyze");
        }

        JsonNode ai = geminiClientService.analyzeResumeWithGemini(
                resume.getExtractedText(), user.getIndustryPreference());

        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setUser(user);
        analysis.setResume(resume);
        analysis.setAtsScore(clampScore(ai.path("atsScore").asInt(0)));
        analysis.setQualityScore(clampScore(ai.path("qualityScore").asInt(0)));
        analysis.setAtsDisclaimer(ATS_DISCLAIMER);
        analysis.setDetectedIndustry(textOrDefault(ai, "detectedIndustry", "Other professions"));
        analysis.setCandidateName(textOrDefault(ai, "candidateName", user.getFullName()));
        analysis.setContactInfo(textOrDefault(ai, "contactInfo", ""));
        analysis.setProfessionalSummary(textOrDefault(ai, "professionalSummary", ""));
        analysis.setFormattingAnalysis(textOrDefault(ai, "formattingAnalysis", ""));
        analysis.setStrengthsJson(toJsonArrayString(ai.path("strengths")));
        analysis.setWeaknessesJson(toJsonArrayString(ai.path("weaknesses")));
        analysis.setMissingKeywordsJson(toJsonArrayString(ai.path("missingKeywords")));
        analysis.setSuggestionsJson(toJsonArrayString(ai.path("suggestions")));
        analysis.setProjectsJson(toJsonArrayString(ai.path("projects")));
        analysis.setAchievementsJson(toJsonArrayString(ai.path("achievements")));
        analysis.setRawAiJson(ai.toString());

        analysis = analysisRepository.save(analysis);

        saveSkills(analysis, ai.path("skills"));
        saveEducation(analysis, ai.path("education"));
        saveExperience(analysis, ai.path("experience"));
        saveCertifications(analysis, ai.path("certifications"));
        saveRecommendedJobs(analysis, ai.path("recommendedJobs"));
        saveSkillGaps(analysis, ai.path("skillGaps"));
        saveLearningRoadmap(analysis, user, ai.path("learningRoadmap"));

        return buildAnalysisResponse(analysis);
    }

    public List<AnalysisHistorySummary> getHistory() {
        User user = userPrincipalUtil.getCurrentUser();
        List<ResumeAnalysis> list = analysisRepository.findByUserIdOrderByAnalyzedAtDesc(user.getId());
        return list.stream().map(a -> {
            AnalysisHistorySummary s = new AnalysisHistorySummary();
            s.setId(a.getId());
            s.setResumeId(a.getResume().getId());
            s.setResumeName(a.getResume().getFileName());
            s.setAtsScore(a.getAtsScore());
            s.setQualityScore(a.getQualityScore());
            s.setDetectedIndustry(a.getDetectedIndustry());
            s.setAnalyzedAt(a.getAnalyzedAt());
            s.setRecommendedJobTitles(
                    recommendedJobRepository.findByAnalysisId(a.getId()).stream()
                            .filter(Objects::nonNull)
                            .map(job -> job.getJobTitle()).toList());
            s.setMissingSkills(
                    skillGapRepository.findByAnalysisId(a.getId()).stream()
                            .filter(Objects::nonNull)
                            .map(gap -> gap.getSkillName()).toList());
            return s;
        }).toList();
    }

    public AnalysisResponse getAnalysis(Long analysisId) {
        User user = userPrincipalUtil.getCurrentUser();
        ResumeAnalysis analysis = analysisRepository.findByIdAndUserId(analysisId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Analysis report not found"));
        return buildAnalysisResponse(analysis);
    }

    @Transactional
    public void deleteAnalysis(Long analysisId) {
        User user = userPrincipalUtil.getCurrentUser();
        ResumeAnalysis analysis = analysisRepository.findByIdAndUserId(analysisId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Analysis report not found"));
        analysisRepository.delete(Objects.requireNonNull(analysis));
    }

    public List<RecommendedJobDto> getRecommendedJobs(Long analysisId) {
        ResumeAnalysis analysis = resolveAnalysis(analysisId);
        return recommendedJobRepository.findByAnalysisId(analysis.getId()).stream()
                .map(this::toRecommendedJobDto)
                .toList();
    }

    public List<SkillGapDto> getSkillGaps(Long analysisId) {
        ResumeAnalysis analysis = resolveAnalysis(analysisId);
        return skillGapRepository.findByAnalysisId(analysis.getId()).stream()
                .map(this::toSkillGapDto)
                .toList();
    }

    private ResumeAnalysis resolveAnalysis(Long analysisId) {
        User user = userPrincipalUtil.getCurrentUser();
        if (analysisId != null) {
            return analysisRepository.findByIdAndUserId(analysisId, user.getId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Analysis report not found"));
        }
        return analysisRepository.findTopByUserIdOrderByAnalyzedAtDesc(user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No resume analysis found yet. Upload and analyze a resume first."));
    }

    private void saveSkills(ResumeAnalysis analysis, JsonNode node) {
        if (!node.isArray()) return;
        for (JsonNode n : node) {
            String name = n.path("skillName").asText("").trim();
            if (name.isEmpty()) continue;
            ResumeSkill s = new ResumeSkill();
            s.setAnalysis(analysis);
            s.setSkillName(name);
            s.setCategory(textOrDefault(n, "category", "Core"));
            s.setProficiencyLevel(textOrDefault(n, "proficiencyLevel", "Intermediate"));
            skillRepository.save(s);
        }
    }

    private void saveEducation(ResumeAnalysis analysis, JsonNode node) {
        if (!node.isArray()) return;
        for (JsonNode n : node) {
            String degree = n.path("degree").asText("").trim();
            if (degree.isEmpty()) continue;
            Education e = new Education();
            e.setAnalysis(analysis);
            e.setDegree(degree);
            e.setInstitution(textOrDefault(n, "institution", ""));
            e.setFieldOfStudy(textOrDefault(n, "fieldOfStudy", ""));
            e.setGraduationYear(textOrDefault(n, "graduationYear", ""));
            e.setGrade(textOrDefault(n, "grade", ""));
            educationRepository.save(e);
        }
    }

    private void saveExperience(ResumeAnalysis analysis, JsonNode node) {
        if (!node.isArray()) return;
        for (JsonNode n : node) {
            String title = n.path("jobTitle").asText("").trim();
            if (title.isEmpty()) continue;
            Experience ex = new Experience();
            ex.setAnalysis(analysis);
            ex.setJobTitle(title);
            ex.setCompany(textOrDefault(n, "company", ""));
            ex.setDuration(textOrDefault(n, "duration", ""));
            ex.setDescription(textOrDefault(n, "description", ""));
            experienceRepository.save(ex);
        }
    }

    private void saveCertifications(ResumeAnalysis analysis, JsonNode node) {
        if (!node.isArray()) return;
        for (JsonNode n : node) {
            String name = n.path("certificationName").asText("").trim();
            if (name.isEmpty()) continue;
            Certification c = new Certification();
            c.setAnalysis(analysis);
            c.setCertificationName(name);
            c.setIssuingOrganization(textOrDefault(n, "issuingOrganization", ""));
            c.setIssueYear(textOrDefault(n, "issueYear", ""));
            c.setIsLicense(n.path("isLicense").asBoolean(false));
            certificationRepository.save(c);
        }
    }

    private void saveRecommendedJobs(ResumeAnalysis analysis, JsonNode node) {
        if (!node.isArray()) return;
        for (JsonNode n : node) {
            String title = n.path("jobTitle").asText("").trim();
            if (title.isEmpty()) continue;
            RecommendedJob r = new RecommendedJob();
            r.setAnalysis(analysis);
            r.setJobTitle(title);
            r.setIndustry(textOrDefault(n, "industry", analysis.getDetectedIndustry()));
            r.setMatchReason(textOrDefault(n, "matchReason", ""));
            r.setMatchingSkillsJson(toJsonArrayString(n.path("matchingSkills")));
            r.setMissingSkillsJson(toJsonArrayString(n.path("missingSkills")));
            r.setRequiredQualificationsJson(toJsonArrayString(n.path("requiredQualifications")));
            r.setSuggestedSkillsJson(toJsonArrayString(n.path("suggestedSkills")));
            r.setRegulatedProfession(n.path("regulatedProfession").asBoolean(false));
            r.setLicenseStatus(textOrDefault(n, "licenseStatus", "Not a regulated profession"));
            recommendedJobRepository.save(r);
        }
    }

    private void saveSkillGaps(ResumeAnalysis analysis, JsonNode node) {
        if (!node.isArray()) return;
        for (JsonNode n : node) {
            String skill = n.path("skillName").asText("").trim();
            if (skill.isEmpty()) continue;
            SkillGapAnalysis sg = new SkillGapAnalysis();
            sg.setAnalysis(analysis);
            sg.setSkillName(skill);
            sg.setPriority(textOrDefault(n, "priority", "MEDIUM").toUpperCase());
            sg.setCurrentLevel(textOrDefault(n, "currentLevel", "None"));
            sg.setRequiredLevel(textOrDefault(n, "requiredLevel", "Proficient"));
            sg.setReason(textOrDefault(n, "reason", ""));
            skillGapRepository.save(sg);
        }
    }

    private void saveLearningRoadmap(ResumeAnalysis analysis, User user, JsonNode node) {
        if (!node.isArray()) return;
        int seq = 1;
        for (JsonNode n : node) {
            String skill = n.path("skillName").asText("").trim();
            if (skill.isEmpty()) continue;
            LearningRoadmap item = new LearningRoadmap();
            item.setAnalysis(analysis);
            item.setUser(user);
            item.setSkillName(skill);
            item.setPriority(textOrDefault(n, "priority", "MEDIUM").toUpperCase());
            item.setReason(textOrDefault(n, "reason", ""));
            item.setLearningSequence(n.path("learningSequence").asInt(seq));
            item.setEstimatedHours(n.path("estimatedHours").asInt(10));
            item.setResourceSuggestion(textOrDefault(n, "resourceSuggestion", ""));
            item = roadmapRepository.save(item);

            UserSkillProgress progress = new UserSkillProgress();
            progress.setUser(user);
            progress.setRoadmapItem(item);
            progress.setSkillName(skill);
            progress.setStatus("NOT_STARTED");
            progressRepository.save(progress);
            seq++;
        }
    }

    public AnalysisResponse buildAnalysisResponse(ResumeAnalysis a) {
        AnalysisResponse res = new AnalysisResponse();
        res.setId(a.getId());
        res.setResumeId(a.getResume().getId());
        res.setResumeName(a.getResume().getFileName());
        res.setAtsScore(a.getAtsScore());
        res.setQualityScore(a.getQualityScore());
        res.setAtsDisclaimer(a.getAtsDisclaimer());
        res.setDetectedIndustry(a.getDetectedIndustry());
        res.setCandidateName(a.getCandidateName());
        res.setContactInfo(a.getContactInfo());
        res.setProfessionalSummary(a.getProfessionalSummary());
        res.setFormattingAnalysis(a.getFormattingAnalysis());
        res.setStrengths(parseStringList(a.getStrengthsJson()));
        res.setWeaknesses(parseStringList(a.getWeaknessesJson()));
        res.setMissingKeywords(parseStringList(a.getMissingKeywordsJson()));
        res.setSuggestions(parseStringList(a.getSuggestionsJson()));
        res.setProjects(parseStringList(a.getProjectsJson()));
        res.setAchievements(parseStringList(a.getAchievementsJson()));
        res.setAnalyzedAt(a.getAnalyzedAt());

        res.setSkills(skillRepository.findByAnalysisId(a.getId()).stream().map(s -> {
            SkillDto d = new SkillDto();
            d.setId(s.getId());
            d.setSkillName(s.getSkillName());
            d.setCategory(s.getCategory());
            d.setProficiencyLevel(s.getProficiencyLevel());
            return d;
        }).toList());

        res.setEducation(educationRepository.findByAnalysisId(a.getId()).stream().map(e -> {
            EducationDto d = new EducationDto();
            d.setId(e.getId());
            d.setDegree(e.getDegree());
            d.setInstitution(e.getInstitution());
            d.setFieldOfStudy(e.getFieldOfStudy());
            d.setGraduationYear(e.getGraduationYear());
            d.setGrade(e.getGrade());
            return d;
        }).toList());

        res.setExperience(experienceRepository.findByAnalysisId(a.getId()).stream().map(ex -> {
            ExperienceDto d = new ExperienceDto();
            d.setId(ex.getId());
            d.setJobTitle(ex.getJobTitle());
            d.setCompany(ex.getCompany());
            d.setDuration(ex.getDuration());
            d.setDescription(ex.getDescription());
            return d;
        }).toList());

        res.setCertifications(certificationRepository.findByAnalysisId(a.getId()).stream().map(c -> {
            CertificationDto d = new CertificationDto();
            d.setId(c.getId());
            d.setCertificationName(c.getCertificationName());
            d.setIssuingOrganization(c.getIssuingOrganization());
            d.setIssueYear(c.getIssueYear());
            d.setIsLicense(c.getIsLicense());
            return d;
        }).toList());

        res.setRecommendedJobs(recommendedJobRepository.findByAnalysisId(a.getId()).stream()
                .map(this::toRecommendedJobDto).toList());
        res.setSkillGaps(skillGapRepository.findByAnalysisId(a.getId()).stream()
                .map(this::toSkillGapDto).toList());

        Map<Long, String> progressMap = new HashMap<>();
        progressRepository.findByUserId(a.getUser().getId())
                .forEach(p -> progressMap.put(p.getRoadmapItem().getId(), p.getStatus()));

        res.setLearningRoadmap(roadmapRepository.findByAnalysisIdOrderByLearningSequenceAsc(a.getId()).stream()
                .map(item -> {
                    RoadmapItemDto d = new RoadmapItemDto();
                    d.setId(item.getId());
                    d.setSkillName(item.getSkillName());
                    d.setPriority(item.getPriority());
                    d.setReason(item.getReason());
                    d.setLearningSequence(item.getLearningSequence());
                    d.setEstimatedHours(item.getEstimatedHours());
                    d.setResourceSuggestion(item.getResourceSuggestion());
                    d.setStatus(progressMap.getOrDefault(item.getId(), "NOT_STARTED"));
                    return d;
                }).toList());

        return res;
    }

    private RecommendedJobDto toRecommendedJobDto(RecommendedJob r) {
        RecommendedJobDto d = new RecommendedJobDto();
        d.setId(r.getId());
        d.setJobTitle(r.getJobTitle());
        d.setIndustry(r.getIndustry());
        d.setMatchReason(r.getMatchReason());
        d.setMatchingSkills(parseStringList(r.getMatchingSkillsJson()));
        d.setMissingSkills(parseStringList(r.getMissingSkillsJson()));
        d.setRequiredQualifications(parseStringList(r.getRequiredQualificationsJson()));
        d.setSuggestedSkills(parseStringList(r.getSuggestedSkillsJson()));
        d.setRegulatedProfession(r.getRegulatedProfession());
        d.setLicenseStatus(r.getLicenseStatus());
        return d;
    }

    private SkillGapDto toSkillGapDto(SkillGapAnalysis sg) {
        SkillGapDto d = new SkillGapDto();
        d.setId(sg.getId());
        d.setSkillName(sg.getSkillName());
        d.setPriority(sg.getPriority());
        d.setCurrentLevel(sg.getCurrentLevel());
        d.setRequiredLevel(sg.getRequiredLevel());
        d.setReason(sg.getReason());
        return d;
    }

    private int clampScore(int val) {
        return Math.max(0, Math.min(100, val));
    }

    private String textOrDefault(JsonNode node, String field, String fallback) {
        String val = node.path(field).asText("");
        return val.isBlank() ? fallback : val.trim();
    }

    private String toJsonArrayString(JsonNode node) {
        try {
            if (node != null && node.isArray()) {
                return objectMapper.writeValueAsString(node);
            }
            return "[]";
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<String> parseStringList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}

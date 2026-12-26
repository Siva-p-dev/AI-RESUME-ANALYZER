package com.airesumeanalyzer.service;

import com.airesumeanalyzer.dto.AnalysisDtos.JobMatchRequest;
import com.airesumeanalyzer.dto.AnalysisDtos.JobMatchResponse;
import com.airesumeanalyzer.entity.JobMatch;
import com.airesumeanalyzer.entity.Resume;
import com.airesumeanalyzer.entity.User;
import com.airesumeanalyzer.exception.ApiException;
import com.airesumeanalyzer.repository.JobMatchRepository;
import com.airesumeanalyzer.repository.ResumeRepository;
import com.airesumeanalyzer.util.UserPrincipalUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JobMatchingService {

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with",
            "by", "from", "is", "are", "was", "were", "be", "been", "being", "have", "has", "had",
            "will", "would", "should", "could", "can", "may", "might", "this", "that", "these",
            "those", "as", "we", "you", "our", "your", "their", "they", "it", "its", "into", "about"
    );

    private static final List<String> MANDATORY_QUAL_PATTERNS = List.of(
            "mbbs", "md", "ms", "bds", "bams", "bhms", "nursing license", "registered nurse", "rn",
            "medical license", "medical registration", "mci", "nmc", "cpa", "ca", "chartered accountant",
            "cfa", "bar council", "llb", "llm", "b.ed", "teaching license", "pe license",
            "professional engineer", "b.tech", "b.e.", "bachelor", "master", "phd", "mba"
    );

    private static final List<String> UNIVERSAL_SKILLS = List.of(
            "java", "spring boot", "sql", "mysql", "postgresql", "react", "javascript", "python",
            "docker", "kubernetes", "rest api", "microservices", "hibernate", "aws", "git",
            "clinical", "patient care", "diagnosis", "pharmacology", "emr", "ehr", "surgery", "triage",
            "accounting", "financial modeling", "taxation", "auditing", "excel", "tally", "sap", "ifrs",
            "sales", "negotiation", "crm", "lead generation", "account management", "b2b", "b2c",
            "marketing", "seo", "digital marketing", "branding", "campaign management", "analytics",
            "business analysis", "requirement gathering", "stakeholder management", "agile", "scrum",
            "autocad", "solidworks", "cad", "thermodynamics", "hvac", "plc", "circuit design",
            "structural analysis", "staad", "project management", "curriculum", "pedagogy", "classroom",
            "hospitality", "guest relations", "front office", "food safety", "communication", "leadership"
    );

    private static final Map<String, Set<String>> SYNONYMS = Map.of(
            "rest", Set.of("restful", "apis", "api", "webservice"),
            "database", Set.of("sql", "mysql", "postgresql", "rdbms"),
            "doctor", Set.of("physician", "clinician", "medical", "mbbs"),
            "accounting", Set.of("bookkeeping", "finance", "ledger", "audit"),
            "sales", Set.of("revenue", "business development", "client acquisition"),
            "management", Set.of("leadership", "supervision", "operations"),
            "engineering", Set.of("design", "technical", "systems")
    );

    private final ResumeRepository resumeRepository;
    private final JobMatchRepository jobMatchRepository;
    private final UserPrincipalUtil userPrincipalUtil;
    private final ObjectMapper objectMapper;

    public JobMatchingService(ResumeRepository resumeRepository,
                              JobMatchRepository jobMatchRepository,
                              UserPrincipalUtil userPrincipalUtil,
                              ObjectMapper objectMapper) {
        this.resumeRepository = resumeRepository;
        this.jobMatchRepository = jobMatchRepository;
        this.userPrincipalUtil = userPrincipalUtil;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public JobMatchResponse matchJob(JobMatchRequest request) {
        User user = userPrincipalUtil.getCurrentUser();
        Resume resume = resumeRepository.findByIdAndUserId(request.getResumeId(), user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resume not found"));

        String resumeText = resume.getExtractedText() != null ? resume.getExtractedText() : "";
        String jdText = request.getJobDescription();

        List<String> resumeTokens = tokenize(resumeText);
        List<String> jdTokens = tokenize(jdText);

        double cosine = round2(computeCosineSimilarity(resumeTokens, jdTokens) * 100.0);
        double tfidf = round2(computeTfIdfSimilarity(resumeTokens, jdTokens) * 100.0);
        double semantic = round2(computeSemanticSimilarity(resumeTokens, jdTokens) * 100.0);

        String lowerResume = resumeText.toLowerCase();
        String lowerJd = jdText.toLowerCase();

        // Skill matching
        List<String> jdSkills = extractSkills(lowerJd);
        List<String> matchingSkills = new ArrayList<>();
        List<String> missingPreferred = new ArrayList<>();
        for (String skill : jdSkills) {
            if (lowerResume.contains(skill)) {
                matchingSkills.add(skill);
            } else {
                missingPreferred.add(skill);
            }
        }
        double skillScore = jdSkills.isEmpty() ? cosine : round2((matchingSkills.size() * 100.0) / jdSkills.size());

        // Mandatory qualification check (kept strictly separate from preferred skills)
        List<String> missingMandatory = checkMandatoryQualifications(lowerResume, lowerJd);
        boolean mandatoryMet = missingMandatory.isEmpty();

        double educationScore = mandatoryMet ? computeEducationScore(lowerResume, lowerJd) : 25.0;
        double experienceScore = computeExperienceScore(lowerResume, lowerJd);

        // Weighted explainable score; cap at 45% if mandatory qualifications are missing
        double rawOverall = (0.20 * tfidf) + (0.20 * cosine) + (0.20 * semantic)
                + (0.25 * skillScore) + (0.10 * educationScore) + (0.05 * experienceScore);
        double overall = mandatoryMet ? round2(rawOverall) : round2(Math.min(rawOverall, 45.0));

        String explanation = buildExplanation(overall, mandatoryMet, missingMandatory, matchingSkills, missingPreferred);

        JobMatch entity = new JobMatch();
        entity.setUser(user);
        entity.setResume(resume);
        entity.setJobTitle(request.getJobTitle() != null && !request.getJobTitle().isBlank()
                ? request.getJobTitle().trim() : "Target Role Comparison");
        entity.setJobDescription(jdText);
        entity.setOverallMatchPercentage(overall);
        entity.setTfidfSimilarity(tfidf);
        entity.setCosineSimilarity(cosine);
        entity.setSemanticSimilarity(semantic);
        entity.setSkillMatchScore(skillScore);
        entity.setEducationMatchScore(educationScore);
        entity.setExperienceMatchScore(experienceScore);
        entity.setMandatoryQualificationsMet(mandatoryMet);
        entity.setMissingMandatoryJson(toJson(missingMandatory));
        entity.setMatchingSkillsJson(toJson(matchingSkills));
        entity.setMissingPreferredJson(toJson(missingPreferred));
        entity.setExplanation(explanation);

        entity = jobMatchRepository.save(entity);
        return toDto(entity);
    }

    public List<JobMatchResponse> getHistory() {
        User user = userPrincipalUtil.getCurrentUser();
        return jobMatchRepository.findByUserIdOrderByMatchedAtDesc(user.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    private List<String> checkMandatoryQualifications(String lowerResume, String lowerJd) {
        List<String> missing = new ArrayList<>();
        boolean jdMentionsMandatory = lowerJd.contains("mandatory") || lowerJd.contains("required")
                || lowerJd.contains("must have") || lowerJd.contains("license") || lowerJd.contains("registration");
        if (!jdMentionsMandatory) return missing;

        for (String qual : MANDATORY_QUAL_PATTERNS) {
            if (containsWord(lowerJd, qual) && !containsWord(lowerResume, qual)) {
                missing.add(qual.toUpperCase());
            }
        }
        return missing;
    }

    private boolean containsWord(String text, String term) {
        Pattern p = Pattern.compile("\\b" + Pattern.quote(term) + "\\b");
        return p.matcher(text).find();
    }

    private double computeEducationScore(String lowerResume, String lowerJd) {
        List<String> eduTerms = List.of("bachelor", "master", "phd", "b.tech", "m.tech", "mba", "mbbs", "md", "diploma", "degree");
        int jdCount = 0;
        int matched = 0;
        for (String t : eduTerms) {
            if (lowerJd.contains(t)) {
                jdCount++;
                if (lowerResume.contains(t)) matched++;
            }
        }
        if (jdCount == 0) return 80.0;
        return round2((matched * 100.0) / jdCount);
    }

    private double computeExperienceScore(String lowerResume, String lowerJd) {
        int jdYears = extractMaxYears(lowerJd);
        int resYears = extractMaxYears(lowerResume);
        if (jdYears == 0) return 80.0;
        if (resYears >= jdYears) return 100.0;
        return round2(Math.max(20.0, (resYears * 100.0) / jdYears));
    }

    private int extractMaxYears(String text) {
        Matcher m = Pattern.compile("(\\d+)\\+?\\s*years?").matcher(text);
        int max = 0;
        while (m.find()) {
            try {
                max = Math.max(max, Integer.parseInt(m.group(1)));
            } catch (NumberFormatException ignored) {}
        }
        return max;
    }

    private List<String> extractSkills(String lowerText) {
        List<String> found = new ArrayList<>();
        for (String s : UNIVERSAL_SKILLS) {
            if (lowerText.contains(s)) found.add(s);
        }
        return found;
    }

    private List<String> tokenize(String text) {
        String[] raw = text.toLowerCase().replaceAll("[^a-z0-9+.# ]", " ").split("\\s+");
        List<String> tokens = new ArrayList<>();
        for (String t : raw) {
            if (t.length() > 1 && !STOP_WORDS.contains(t)) tokens.add(t);
        }
        return tokens;
    }

    private double computeCosineSimilarity(List<String> a, List<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        Map<String, Integer> freqA = freqMap(a);
        Map<String, Integer> freqB = freqMap(b);
        Set<String> vocab = new HashSet<>(freqA.keySet());
        vocab.addAll(freqB.keySet());

        double dot = 0, normA = 0, normB = 0;
        for (String w : vocab) {
            int va = freqA.getOrDefault(w, 0);
            int vb = freqB.getOrDefault(w, 0);
            dot += va * vb;
            normA += va * va;
            normB += vb * vb;
        }
        return (normA == 0 || normB == 0) ? 0.0 : dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private double computeTfIdfSimilarity(List<String> a, List<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        Map<String, Integer> freqA = freqMap(a);
        Map<String, Integer> freqB = freqMap(b);
        Set<String> vocab = new HashSet<>(freqA.keySet());
        vocab.addAll(freqB.keySet());

        double dot = 0, normA = 0, normB = 0;
        for (String w : vocab) {
            int df = (freqA.containsKey(w) ? 1 : 0) + (freqB.containsKey(w) ? 1 : 0);
            double idf = Math.log(1.0 + (2.0 / df));
            double wa = ((double) freqA.getOrDefault(w, 0) / a.size()) * idf;
            double wb = ((double) freqB.getOrDefault(w, 0) / b.size()) * idf;
            dot += wa * wb;
            normA += wa * wa;
            normB += wb * wb;
        }
        return (normA == 0 || normB == 0) ? 0.0 : dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private double computeSemanticSimilarity(List<String> a, List<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        Set<String> expandedA = expandTokens(a);
        Set<String> setB = new HashSet<>(b);
        long matches = setB.stream().filter(expandedA::contains).count();
        return Math.min(1.0, (double) matches / Math.max(1, setB.size()));
    }

    private Set<String> expandTokens(List<String> tokens) {
        Set<String> set = new HashSet<>(tokens);
        for (String t : tokens) {
            SYNONYMS.forEach((k, syns) -> {
                if (t.equals(k) || syns.contains(t)) {
                    set.add(k);
                    set.addAll(syns);
                }
            });
        }
        return set;
    }

    private Map<String, Integer> freqMap(List<String> tokens) {
        Map<String, Integer> map = new HashMap<>();
        for (String t : tokens) map.put(t, map.getOrDefault(t, 0) + 1);
        return map;
    }

    private String buildExplanation(double overall, boolean mandatoryMet, List<String> missingMandatory,
                                    List<String> matchingSkills, List<String> missingPreferred) {
        StringBuilder sb = new StringBuilder();
        sb.append("Overall Match: ").append(overall).append("%. ");
        if (!mandatoryMet) {
            sb.append("WARNING: Missing mandatory qualification(s): ")
              .append(String.join(", ", missingMandatory))
              .append(". Overall score is capped because mandatory qualifications cannot be overridden by keyword similarity. ");
        } else {
            sb.append("Mandatory qualification checks passed. ");
        }
        if (!matchingSkills.isEmpty()) {
            sb.append("Matched skills: ").append(String.join(", ", matchingSkills)).append(". ");
        }
        if (!missingPreferred.isEmpty()) {
            sb.append("Missing preferred skills: ").append(String.join(", ", missingPreferred)).append(".");
        }
        return sb.toString().trim();
    }

    private JobMatchResponse toDto(JobMatch m) {
        JobMatchResponse d = new JobMatchResponse();
        d.setId(m.getId());
        d.setResumeId(m.getResume().getId());
        d.setResumeName(m.getResume().getFileName());
        d.setJobTitle(m.getJobTitle());
        d.setJobDescription(m.getJobDescription());
        d.setOverallMatchPercentage(m.getOverallMatchPercentage());
        d.setTfidfSimilarity(m.getTfidfSimilarity());
        d.setCosineSimilarity(m.getCosineSimilarity());
        d.setSemanticSimilarity(m.getSemanticSimilarity());
        d.setSkillMatchScore(m.getSkillMatchScore());
        d.setEducationMatchScore(m.getEducationMatchScore());
        d.setExperienceMatchScore(m.getExperienceMatchScore());
        d.setMandatoryQualificationsMet(m.getMandatoryQualificationsMet());
        d.setMissingMandatoryQualifications(fromJson(m.getMissingMandatoryJson()));
        d.setMatchingSkills(fromJson(m.getMatchingSkillsJson()));
        d.setMissingPreferredSkills(fromJson(m.getMissingPreferredJson()));
        d.setExplanation(m.getExplanation());
        d.setMatchedAt(m.getMatchedAt());
        return d;
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private String toJson(List<String> list) {
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<String> fromJson(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}

package com.airesumeanalyzer.service;

import com.airesumeanalyzer.exception.ApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class GeminiClientService {

    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public GeminiClientService(
            @Value("${app.gemini.api-key:}") String apiKey,
            @Value("${app.gemini.model:gemini-2.0-flash}") String model,
            ObjectMapper objectMapper) {
        this.apiKey = apiKey;
        this.model = model;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public JsonNode analyzeResumeWithGemini(String resumeText, String industryHint) {
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("your_google_gemini_api_key")) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Google Gemini API key is not configured. Please set GEMINI_API_KEY in backend/.env.");
        }

        String prompt = buildAnalysisPrompt(resumeText, industryHint);
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent?key=" + apiKey;

        try {
            Map<String, Object> body = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", prompt)))
                    ),
                    "generationConfig", Map.of(
                            "temperature", 0.2,
                            "responseMimeType", "application/json"
                    )
            );

            String requestJson = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Gemini API returned HTTP " + response.statusCode() + ": " + response.body());
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            if (textNode.isMissingNode() || textNode.asText().isBlank()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "Gemini API returned an empty analysis response");
            }

            String cleanedJson = stripMarkdownFences(textNode.asText());
            JsonNode parsed = objectMapper.readTree(cleanedJson);
            validateAiOutput(parsed);
            return parsed;
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Failed to analyze resume with Gemini API: " + e.getMessage());
        }
    }

    public String extractTextFromImage(byte[] imageBytes, String mimeType) {
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("your_google_gemini_api_key")) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Google Gemini API key is not configured. Please set GEMINI_API_KEY in backend/.env to extract text from resume images.");
        }

        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent?key=" + apiKey;

        try {
            String base64 = Base64.getEncoder().encodeToString(imageBytes);
            Map<String, Object> body = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(
                                    Map.of("text", "Transcribe all text from this resume image accurately, preserving section headings, bullet points, dates, skills, education, and contact details. Return only the plain extracted text."),
                                    Map.of("inlineData", Map.of(
                                            "mimeType", mimeType,
                                            "data", base64
                                    ))
                            ))
                    ),
                    "generationConfig", Map.of("temperature", 0.1)
            );

            String requestJson = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Gemini OCR returned HTTP " + response.statusCode() + ": " + response.body());
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            if (textNode.isMissingNode() || textNode.asText().isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Could not extract readable text from the uploaded resume image.");
            }
            return textNode.asText().trim();
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Failed to extract text from resume image: " + e.getMessage());
        }
    }

    private void validateAiOutput(JsonNode parsed) {
        if (!parsed.isObject()
                || !parsed.has("atsScore")
                || !parsed.has("qualityScore")
                || !parsed.has("detectedIndustry")) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Gemini AI response did not match the required structured JSON schema");
        }
    }

    private String stripMarkdownFences(String raw) {
        String s = raw.trim();
        if (s.startsWith("```json")) {
            s = s.substring(7);
        } else if (s.startsWith("```")) {
            s = s.substring(3);
        }
        if (s.endsWith("```")) {
            s = s.substring(0, s.length() - 3);
        }
        return s.trim();
    }

    private String buildAnalysisPrompt(String resumeText, String industryHint) {
        return """
                You are an expert universal career coach, ATS evaluator, and multi-industry HR specialist.
                Analyze the following resume across ANY industry (IT & Software Development, Medical & Healthcare, Business & Management, Sales & Marketing, Finance & Accounting, Education, Mechanical/Civil/Electrical Engineering, Hospitality, or other professions).
                Candidate industry preference hint (use actual resume content as primary truth): %s

                Return ONLY a valid JSON object matching this exact structure:
                {
                  "atsScore": <integer 0-100>,
                  "qualityScore": <integer 0-100>,
                  "detectedIndustry": "<industry name>",
                  "candidateName": "<name or 'Not Specified'>",
                  "contactInfo": "<email / phone / location summary>",
                  "professionalSummary": "<2-3 sentence objective summary>",
                  "formattingAnalysis": "<assessment of structure, readability, section clarity, length>",
                  "strengths": ["<strength 1>", "<strength 2>"],
                  "weaknesses": ["<weakness 1>", "<weakness 2>"],
                  "missingKeywords": ["<keyword 1>", "<keyword 2>"],
                  "suggestions": ["<actionable suggestion 1>", "<actionable suggestion 2>"],
                  "projects": ["<project or key initiative 1>"],
                  "achievements": ["<achievement 1>"],
                  "skills": [
                    {"skillName": "<skill>", "category": "<Technical|Clinical|Business|Domain|Soft>", "proficiencyLevel": "<Beginner|Intermediate|Advanced>"}
                  ],
                  "education": [
                    {"degree": "<degree>", "institution": "<school>", "fieldOfStudy": "<field>", "graduationYear": "<year>", "grade": "<grade or N/A>"}
                  ],
                  "experience": [
                    {"jobTitle": "<role>", "company": "<org>", "duration": "<dates>", "description": "<summary>"}
                  ],
                  "certifications": [
                    {"certificationName": "<cert or license>", "issuingOrganization": "<issuer>", "issueYear": "<year>", "isLicense": <true|false>}
                  ],
                  "recommendedJobs": [
                    {
                      "jobTitle": "<role>",
                      "industry": "<industry>",
                      "matchReason": "<why this fits the candidate's actual resume>",
                      "matchingSkills": ["<skill>"],
                      "missingSkills": ["<skill>"],
                      "requiredQualifications": ["<degree/license/requirement>"],
                      "suggestedSkills": ["<skill to learn>"],
                      "regulatedProfession": <true|false>,
                      "licenseStatus": "<e.g., Registration verified / Mandatory license required before practice / Not a regulated profession>"
                    }
                  ],
                  "skillGaps": [
                    {"skillName": "<missing skill>", "priority": "<HIGH|MEDIUM|LOW>", "currentLevel": "<None|Basic>", "requiredLevel": "<Intermediate|Proficient|Mandatory>", "reason": "<why needed>"}
                  ],
                  "learningRoadmap": [
                    {"skillName": "<skill>", "priority": "<HIGH|MEDIUM|LOW>", "reason": "<why learn>", "learningSequence": <1..N>, "estimatedHours": <integer>, "resourceSuggestion": "<course/topic>"}
                  ]
                }

                Resume Text:
                %s
                """.formatted(industryHint != null ? industryHint : "Auto-detect", resumeText);
    }
}

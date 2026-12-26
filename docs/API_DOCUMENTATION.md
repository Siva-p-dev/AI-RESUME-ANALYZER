# API Documentation — AI Resume Analyzer

Base URL: `http://localhost:8080/api`
All protected endpoints require `Authorization: Bearer <accessToken>`.

## Authentication (Public)
- `POST /api/auth/register` — Register a new candidate account.
- `POST /api/auth/login` — Authenticate and receive `accessToken`, `refreshToken`, and user info.
- `POST /api/auth/refresh` — Refresh an expired access token.
- `POST /api/auth/logout` — Log out the current session.
- `POST /api/auth/forgot-password` — Request/process password reset for a candidate email.

## Resumes (Protected)
- `POST /api/resumes/upload` — Multipart upload (`file`, optional `resumeId` for new version). Supports PDF & DOCX up to 10MB.
- `GET /api/resumes` — List all resumes owned by the authenticated user.
- `GET /api/resumes/{id}` — Get resume details and extracted text.
- `DELETE /api/resumes/{id}` — Delete resume metadata and stored file.

## Resume Analysis & History (Protected)
- `POST /api/analysis/resume/{resumeId}` — Run Google Gemini AI analysis on the resume and persist all structured results.
- `GET /api/analysis/history` — List all saved analyses for the authenticated user.
- `GET /api/analysis/{analysisId}` — Get full analysis report (scores, skills, education, experience, certifications, recommendations, skill gaps, roadmap).
- `DELETE /api/analysis/{analysisId}` — Delete a specific analysis report.

## Recommendations (Protected)
- `GET /api/recommendations/jobs` — Get recommended jobs from the latest (or `analysisId` query param) analysis.
- `GET /api/recommendations/skills` — Get skill gap analysis from the latest (or `analysisId` query param) analysis.

## Job Description Matching (Protected)
- `POST /api/matching/analyze` — Compare a resume (`resumeId`) against a pasted `jobDescription` (and optional `jobTitle`) using TF-IDF, Cosine Similarity, Semantic Similarity, Skill, Education, Experience, and Mandatory Qualification checks.
- `GET /api/matching/history` — Get all saved job match reports for the user.

## Learning Roadmap (Protected)
- `GET /api/learning/roadmap` — Get the personalized learning roadmap with current user progress.
- `PUT /api/learning/progress/{skillId}` — Update skill progress (`NOT_STARTED`, `LEARNING`, `COMPLETED`).

## Profile (Protected)
- `GET /api/profile` — Get candidate profile.
- `PUT /api/profile` — Update candidate profile.

# Database Design — AI Resume Analyzer

## Overview
The database (`ai_resume_analyzer`) uses MySQL 8+ with 12 normalized tables, foreign keys with `ON DELETE CASCADE`, and indexes on user, resume, and timestamp columns.

## Tables
1. **users**: Candidate account details, BCrypt password hash, industry preference, target role, phone, location, summary, and password reset token.
2. **resumes**: Uploaded file metadata (`file_name`, `stored_file_name`, `file_path`, `file_type`, `file_size_bytes`, `version_number`, `extracted_text`, `is_active`), owned by `user_id`. Binary files are stored on the controlled backend filesystem (`uploads/user_<id>/`).
3. **resume_analysis**: Structured AI analysis results (`ats_score`, `quality_score`, `ats_disclaimer`, `detected_industry`, `candidate_name`, `contact_info`, `professional_summary`, `formatting_analysis`, `strengths_json`, `weaknesses_json`, `missing_keywords_json`, `suggestions_json`, `projects_json`, `achievements_json`, `raw_ai_json`).
4. **resume_skills**: Extracted skills per analysis (`skill_name`, `category`, `proficiency_level`).
5. **education**: Extracted education entries (`degree`, `institution`, `field_of_study`, `graduation_year`, `grade`).
6. **experience**: Extracted work experience entries (`job_title`, `company`, `duration`, `description`).
7. **certifications**: Extracted certifications and professional licenses (`certification_name`, `issuing_organization`, `issue_year`, `is_license`).
8. **recommended_jobs**: Universal job recommendations per analysis (`job_title`, `industry`, `match_reason`, `matching_skills_json`, `missing_skills_json`, `required_qualifications_json`, `suggested_skills_json`, `regulated_profession`, `license_status`).
9. **job_matches**: Job description matching results (`job_title`, `job_description`, `overall_match_percentage`, `tfidf_similarity`, `cosine_similarity`, `semantic_similarity`, `skill_match_score`, `education_match_score`, `experience_match_score`, `mandatory_qualifications_met`, `missing_mandatory_json`, `matching_skills_json`, `missing_preferred_json`, `explanation`).
10. **skill_gap_analysis**: Identified skill gaps per analysis (`skill_name`, `priority`, `current_level`, `required_level`, `reason`).
11. **learning_roadmaps**: Personalized learning roadmap items (`skill_name`, `priority`, `reason`, `learning_sequence`, `estimated_hours`, `resource_suggestion`).
12. **user_skill_progress**: Persistent learning status (`NOT_STARTED`, `LEARNING`, `COMPLETED`) per user and skill.

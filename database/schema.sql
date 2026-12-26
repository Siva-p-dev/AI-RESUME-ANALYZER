-- AI-Based Resume Analyzer and Universal Job Matcher
-- MySQL 8.0+ Normalized Schema

CREATE DATABASE IF NOT EXISTS ai_resume_analyzer
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ai_resume_analyzer;

-- 1. users (Candidates only - no admin roles)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(190) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    industry_preference VARCHAR(100) DEFAULT 'Other professions',
    target_role VARCHAR(150),
    phone VARCHAR(40),
    location VARCHAR(150),
    professional_bio TEXT,
    reset_token VARCHAR(255),
    reset_token_expiry DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email)
) ENGINE=InnoDB;

-- 2. resumes (Metadata & controlled filesystem path, not large BLOBs)
CREATE TABLE IF NOT EXISTS resumes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(20) NOT NULL,
    file_size_bytes BIGINT NOT NULL,
    version_number INT NOT NULL DEFAULT 1,
    extracted_text LONGTEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_resumes_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_resumes_user (user_id),
    INDEX idx_resumes_uploaded (uploaded_at)
) ENGINE=InnoDB;

-- 3. resume_analysis
CREATE TABLE IF NOT EXISTS resume_analysis (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    resume_id BIGINT NOT NULL,
    ats_score INT NOT NULL,
    quality_score INT NOT NULL,
    ats_disclaimer VARCHAR(500) NOT NULL,
    detected_industry VARCHAR(120) NOT NULL,
    candidate_name VARCHAR(150),
    contact_info VARCHAR(500),
    professional_summary TEXT,
    formatting_analysis TEXT,
    strengths_json JSON,
    weaknesses_json JSON,
    missing_keywords_json JSON,
    suggestions_json JSON,
    projects_json JSON,
    achievements_json JSON,
    raw_ai_json LONGTEXT,
    analyzed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_analysis_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_analysis_resume FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE CASCADE,
    INDEX idx_analysis_user (user_id),
    INDEX idx_analysis_resume (resume_id),
    INDEX idx_analysis_date (analyzed_at)
) ENGINE=InnoDB;

-- 4. resume_skills
CREATE TABLE IF NOT EXISTS resume_skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    analysis_id BIGINT NOT NULL,
    skill_name VARCHAR(150) NOT NULL,
    category VARCHAR(100) DEFAULT 'Core',
    proficiency_level VARCHAR(50) DEFAULT 'Intermediate',
    CONSTRAINT fk_skills_analysis FOREIGN KEY (analysis_id) REFERENCES resume_analysis(id) ON DELETE CASCADE,
    INDEX idx_resume_skills_analysis (analysis_id)
) ENGINE=InnoDB;

-- 5. education
CREATE TABLE IF NOT EXISTS education (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    analysis_id BIGINT NOT NULL,
    degree VARCHAR(200) NOT NULL,
    institution VARCHAR(250),
    field_of_study VARCHAR(200),
    graduation_year VARCHAR(50),
    grade VARCHAR(50),
    CONSTRAINT fk_education_analysis FOREIGN KEY (analysis_id) REFERENCES resume_analysis(id) ON DELETE CASCADE,
    INDEX idx_education_analysis (analysis_id)
) ENGINE=InnoDB;

-- 6. experience
CREATE TABLE IF NOT EXISTS experience (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    analysis_id BIGINT NOT NULL,
    job_title VARCHAR(200) NOT NULL,
    company VARCHAR(200),
    duration VARCHAR(100),
    description TEXT,
    CONSTRAINT fk_experience_analysis FOREIGN KEY (analysis_id) REFERENCES resume_analysis(id) ON DELETE CASCADE,
    INDEX idx_experience_analysis (analysis_id)
) ENGINE=InnoDB;

-- 7. certifications
CREATE TABLE IF NOT EXISTS certifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    analysis_id BIGINT NOT NULL,
    certification_name VARCHAR(255) NOT NULL,
    issuing_organization VARCHAR(200),
    issue_year VARCHAR(50),
    is_license BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_cert_analysis FOREIGN KEY (analysis_id) REFERENCES resume_analysis(id) ON DELETE CASCADE,
    INDEX idx_cert_analysis (analysis_id)
) ENGINE=InnoDB;

-- 8. recommended_jobs
CREATE TABLE IF NOT EXISTS recommended_jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    analysis_id BIGINT NOT NULL,
    job_title VARCHAR(200) NOT NULL,
    industry VARCHAR(120) NOT NULL,
    match_reason TEXT,
    matching_skills_json JSON,
    missing_skills_json JSON,
    required_qualifications_json JSON,
    suggested_skills_json JSON,
    regulated_profession BOOLEAN NOT NULL DEFAULT FALSE,
    license_status VARCHAR(255),
    CONSTRAINT fk_rec_jobs_analysis FOREIGN KEY (analysis_id) REFERENCES resume_analysis(id) ON DELETE CASCADE,
    INDEX idx_rec_jobs_analysis (analysis_id)
) ENGINE=InnoDB;

-- 9. job_matches
CREATE TABLE IF NOT EXISTS job_matches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    resume_id BIGINT NOT NULL,
    job_title VARCHAR(200),
    job_description LONGTEXT NOT NULL,
    overall_match_percentage DOUBLE NOT NULL,
    tfidf_similarity DOUBLE NOT NULL,
    cosine_similarity DOUBLE NOT NULL,
    semantic_similarity DOUBLE NOT NULL,
    skill_match_score DOUBLE NOT NULL,
    education_match_score DOUBLE NOT NULL,
    experience_match_score DOUBLE NOT NULL,
    mandatory_qualifications_met BOOLEAN NOT NULL DEFAULT TRUE,
    missing_mandatory_json JSON,
    matching_skills_json JSON,
    missing_preferred_json JSON,
    explanation TEXT,
    matched_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_job_matches_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_job_matches_resume FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE CASCADE,
    INDEX idx_job_matches_user (user_id),
    INDEX idx_job_matches_date (matched_at)
) ENGINE=InnoDB;

-- 10. skill_gap_analysis
CREATE TABLE IF NOT EXISTS skill_gap_analysis (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    analysis_id BIGINT NOT NULL,
    skill_name VARCHAR(150) NOT NULL,
    priority VARCHAR(30) NOT NULL DEFAULT 'MEDIUM',
    current_level VARCHAR(60) DEFAULT 'None',
    required_level VARCHAR(60) DEFAULT 'Proficient',
    reason TEXT,
    CONSTRAINT fk_skill_gap_analysis FOREIGN KEY (analysis_id) REFERENCES resume_analysis(id) ON DELETE CASCADE,
    INDEX idx_skill_gap_analysis (analysis_id)
) ENGINE=InnoDB;

-- 11. learning_roadmaps
CREATE TABLE IF NOT EXISTS learning_roadmaps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    analysis_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    skill_name VARCHAR(150) NOT NULL,
    priority VARCHAR(30) NOT NULL DEFAULT 'MEDIUM',
    reason TEXT,
    learning_sequence INT NOT NULL,
    estimated_hours INT DEFAULT 10,
    resource_suggestion VARCHAR(300),
    CONSTRAINT fk_roadmap_analysis FOREIGN KEY (analysis_id) REFERENCES resume_analysis(id) ON DELETE CASCADE,
    CONSTRAINT fk_roadmap_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_roadmap_user (user_id),
    INDEX idx_roadmap_analysis (analysis_id)
) ENGINE=InnoDB;

-- 12. user_skill_progress
CREATE TABLE IF NOT EXISTS user_skill_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    roadmap_item_id BIGINT NOT NULL,
    skill_name VARCHAR(150) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'NOT_STARTED',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_progress_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_progress_roadmap FOREIGN KEY (roadmap_item_id) REFERENCES learning_roadmaps(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_roadmap_item (user_id, roadmap_item_id),
    INDEX idx_progress_user (user_id)
) ENGINE=InnoDB;

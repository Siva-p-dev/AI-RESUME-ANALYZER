-- Seed Data for AI Resume Analyzer (Candidate only)
USE ai_resume_analyzer;

-- Sample candidate user (password: Candidate@123, BCrypt hashed)
INSERT INTO users (full_name, email, password_hash, industry_preference, target_role, location, professional_bio)
SELECT 'Aarav Sharma', 'aarav.sharma@example.com',
       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
       'IT and Software Development', 'Java Backend Developer', 'Bengaluru, India',
       'Backend-focused software engineer building scalable REST services with Java, Spring Boot, and MySQL.'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'aarav.sharma@example.com');

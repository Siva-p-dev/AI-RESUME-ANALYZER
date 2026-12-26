# Database Scripts

- `schema.sql`: Creates the `ai_resume_analyzer` database and all 12 normalized tables (`users`, `resumes`, `resume_analysis`, `resume_skills`, `education`, `experience`, `certifications`, `recommended_jobs`, `job_matches`, `skill_gap_analysis`, `learning_roadmaps`, `user_skill_progress`).
- `seed-data.sql`: Seeds sample candidate data for local verification (non-admin candidate user + sample industry reference data).

## Execution
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p ai_resume_analyzer < database/seed-data.sql
```

# Setup Guide — AI Resume Analyzer

## Prerequisites
- **Java 21** (OpenJDK 21+)
- **Maven 3.9+** (or included `mvnw`)
- **Node.js 20+** and **npm**
- **MySQL 8.0+**
- **Google Gemini API Key**

## 1. Database Setup
Run MySQL and execute:
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p ai_resume_analyzer < database/seed-data.sql
```

## 2. Backend Setup
1. Copy `backend/.env.example` to `backend/.env` and set your MySQL credentials, `JWT_SECRET`, and `GEMINI_API_KEY`.
2. Start the Spring Boot backend:
```bash
cd backend
mvn spring-boot:run
```
The API will run on `http://localhost:8080`.

## 3. Frontend Setup
1. Copy `frontend/.env.example` to `frontend/.env`.
2. Install dependencies and start Vite:
```bash
cd frontend
npm install
npm run dev
```
The app will be available at `http://localhost:5173`.

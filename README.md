# Professional AI Resume Builder

An AI-powered web application that helps users create, optimize, and export professional resumes, cover letters, and LinkedIn profiles. The platform also provides AI-driven interview preparation and ATS (Applicant Tracking System) analysis.

## 🚀 Features

- **Resume Builder**: Create and edit professional resumes with real-time preview.
- **AI ATS Analyzer**: Analyze your resume against job descriptions to ensure ATS compatibility.
- **Cover Letter Generator**: Automatically generate tailored cover letters using AI.
- **LinkedIn Optimization**: Get AI-powered suggestions to improve your LinkedIn profile.
- **Interview Prep**: Practice with AI-generated interview questions based on your resume and target role.
- **Export Options**: Download resumes in PDF and DOCX formats.

## 🛠️ Technology Stack

- **Frontend**: Angular 18, TailwindCSS, TypeScript
- **Backend**: Java 21, Spring Boot 3.4, Spring Security (JWT)
- **Database**: PostgreSQL (Production) / H2 (Development)
- **AI Integration**: Local LLM via Ollama
- **Build Tools**: Maven, npm

## ⚙️ Prerequisites

Before you begin, ensure you have met the following requirements:
- **Java 21** installed
- **Node.js** (v18+) and **npm** installed
- **Docker** and **Docker Compose** installed (for PostgreSQL and Ollama)
- **Maven** (optional, the project includes a Maven wrapper `mvnw`)

## 🏃‍♂️ Running the Application Locally

### 1. Start the Database and AI Services
First, start the PostgreSQL database and Ollama service using Docker Compose:
```bash
docker-compose up -d postgres ollama
```

### 2. Start the Backend (Spring Boot)
Open a new terminal and run the backend application. If you are using an IDE like Eclipse or STS, ensure the **Lombok** plugin is installed.

Using the Maven wrapper (Windows):
```powershell
cd backend\backend
.\mvnw.cmd spring-boot:run
```

Using the Maven wrapper (Mac/Linux):
```bash
cd backend/backend
./mvnw spring-boot:run
```
The backend server will start on `http://localhost:8080`.

### 3. Start the Frontend (Angular)
Open another terminal window and run the Angular development server:

```bash
cd frontend
npm install
npm start
```
The frontend application will be available at `http://localhost:4200`.

## 🛡️ Authentication
The application is secured with JWT (JSON Web Tokens). 
When starting the application, a default admin user is seeded into the database:
- **Email**: `admin@local.dev`
- **Password**: `admin123`

## 🤝 Contributing
1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

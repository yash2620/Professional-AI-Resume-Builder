# AI Resume Builder — Local Setup Guide

## Prerequisites

| Tool | Version | Check command |
|------|---------|---------------|
| Docker Desktop | Latest | `docker --version` |
| Java JDK | 17+ | `java --version` |
| Node.js | 18+ | `node --version` |
| Maven | 3.8+ (or use `mvnw` wrapper) | `mvn --version` |

## Quick Start (Windows PowerShell)

```powershell
# From the project root, run:
.\start.ps1
```

This automatically:
1. Starts PostgreSQL + Ollama via Docker
2. Pulls the `qwen2.5:7b` Ollama model
3. Runs the Spring Boot backend (`mvn spring-boot:run`)
4. Installs npm deps & starts Angular dev server (`ng serve`)

## Step-by-Step Manual Setup

### 1. Start Infrastructure (Docker)

```powershell
docker-compose up -d postgres ollama
```

Wait 5 seconds for PostgreSQL to initialize.

### 2. Pull Ollama AI Model

```powershell
docker exec resume-ollama ollama pull qwen2.5:7b
```

> The model is ~4.4 GB on first pull. Can be done in background while setting up other parts.

### 3. Start the Backend

```powershell
cd backend
mvn spring-boot:run
```

Or without a system-wide Maven install:

```powershell
cd backend
./mvnw spring-boot:run
```

The backend starts on **http://localhost:8080**.

### 4. Start the Frontend

```powershell
cd frontend
npm install
npm start
```

The Angular dev server starts on **http://localhost:4200** and proxies `/api` requests to the backend.

## Access the Application

| Service | URL |
|---------|-----|
| Frontend | http://localhost:4200 |
| Backend API | http://localhost:8080 |
| PostgreSQL | localhost:5432 |
| Ollama | http://localhost:11434 |

### Default Login

- **Email:** `admin@local.dev`
- **Password:** `admin123`

## Environment Details

- **Database:** `resume_builder`, user `app`, password `localdev` (port 5432)
- **Ollama model:** `qwen2.5:7b` (port 11434)
- **JWT secret:** Configured in `backend/src/main/resources/application.yml`
- **Uploads & Exports:** Stored in `data/uploads` and `data/exports`

## Troubleshooting

**Port 8080 already in use**
The `start.ps1` script prompts to kill the existing process. Manually:

```powershell
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

**Backend fails to connect to DB**
Ensure Docker containers are running:

```powershell
docker ps
```

If PostgreSQL isn't healthy, restart it:

```powershell
docker-compose restart postgres
```

**Ollama model not responding**
The model may still be pulling. Check progress:

```powershell
docker logs resume-ollama --tail 20
```

**Node/npm errors**
Delete `node_modules` and reinstall:

```powershell
cd frontend
rm -r node_modules
npm install
```

## Stopping Everything

```powershell
# Stop Docker containers (data persists in volumes)
docker-compose down

# Stop backend: Ctrl+C in its terminal
# Stop frontend: Ctrl+C in its terminal
```

To also delete database data:

```powershell
docker-compose down -v
```

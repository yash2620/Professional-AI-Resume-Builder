#!/bin/bash
echo "=== AI Resume Builder - Local Development Setup ==="

echo "[1/5] Starting PostgreSQL and Ollama..."
docker-compose up -d postgres ollama
echo "Waiting for services..."
sleep 5

echo "[2/5] Pulling Ollama model (first time only)..."
docker exec resume-ollama ollama pull qwen2.5:7b || true

echo "[3/5] Starting Spring Boot backend..."
cd backend
mvn spring-boot:run &
BACKEND_PID=$!
cd ..

echo "[4/5] Installing frontend dependencies..."
cd frontend
npm install

echo "[5/5] Starting Angular dev server..."
npx ng serve &
FRONTEND_PID=$!
cd ..

echo ""
echo "=== Setup Complete ==="
echo "Backend:  http://localhost:8080"
echo "Frontend: http://localhost:4200"
echo "Ollama:   http://localhost:11434"
echo "DB:       localhost:5432 (app/localdev)"
echo ""
echo "Login: admin@local.dev / admin123"
echo ""
echo "Press Ctrl+C to stop"

trap "kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; exit" SIGINT SIGTERM
wait

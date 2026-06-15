Write-Host "=== AI Resume Builder - Local Development Setup ===" -ForegroundColor Cyan
Write-Host ""

# Check prerequisites
$hasDocker = Get-Command docker -ErrorAction SilentlyContinue
$hasJava = Get-Command java -ErrorAction SilentlyContinue
$hasNode = Get-Command node -ErrorAction SilentlyContinue
$hasMvn = Get-Command mvn -ErrorAction SilentlyContinue

if (-not $hasDocker) { Write-Host "ERROR: Docker not found. Install Docker Desktop first." -ForegroundColor Red; exit 1 }

# --- Port conflict cleanup ---
$BACKEND_PORT = 8080
$processOnPort = netstat -ano | Select-String ":${BACKEND_PORT}\s" | Where-Object { $_ -match "LISTENING" }
if ($processOnPort) {
    $pid = [int]($processOnPort -replace '.*LISTENING\s+(\d+)', '$1')
    $proc = Get-Process -Id $pid -ErrorAction SilentlyContinue
    if ($proc) {
        Write-Host "Port ${BACKEND_PORT} is in use by $($proc.ProcessName) (PID $pid)." -ForegroundColor Yellow
        $choice = Read-Host "Kill it? (Y/n)"
        if ($choice -ne 'n') {
            Stop-Process -Id $pid -Force
            Write-Host "Killed process $pid on port ${BACKEND_PORT}." -ForegroundColor Green
            Start-Sleep -Seconds 1
        } else {
            Write-Host "Backend will auto-fallback to another port." -ForegroundColor Cyan
        }
    }
}
# Also clean up any orphaned Java processes from a previous backend run
$orphanedJava = Get-Process -Name java -ErrorAction SilentlyContinue | Where-Object {
    $_.CommandLine -match "resume-builder-backend" -or $_.MainWindowTitle -eq ""
}
foreach ($proc in $orphanedJava) {
    try {
        $conn = netstat -ano | Select-String "\s+$($proc.Id)\s*$"
        if (-not $conn) {
            Write-Host "Found orphaned Java process (PID $($proc.Id)), cleaning up..." -ForegroundColor Gray
            Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue
        }
    } catch { }
}
# --- End port cleanup ---

Write-Host "[1/5] Starting PostgreSQL and Ollama..." -ForegroundColor Yellow
docker-compose up -d postgres ollama
Write-Host "Waiting for PostgreSQL to be ready..."
Start-Sleep -Seconds 5

Write-Host "[2/5] Pulling Ollama model (first time only)..." -ForegroundColor Yellow
docker exec resume-ollama ollama pull qwen2.5:7b 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Host "   Ollama not ready yet, will pull model on first request." -ForegroundColor Gray
}

if ($hasMvn) {
    Write-Host "[3/5] Starting Spring Boot backend (port ${BACKEND_PORT}, fallback if busy)..." -ForegroundColor Yellow
    $job1 = Start-Job -ScriptBlock { Set-Location "$using:PWD\backend"; mvn spring-boot:run }
} else {
    Write-Host "[3/5] Building backend with Maven wrapper (port ${BACKEND_PORT}, fallback if busy)..." -ForegroundColor Yellow
    $job1 = Start-Job -ScriptBlock { Set-Location "$using:PWD\backend"; ./mvnw spring-boot:run }
}

if ($hasNode) {
    Write-Host "[4/5] Installing frontend dependencies..." -ForegroundColor Yellow
    Set-Location frontend
    npm install
    Write-Host "[5/5] Starting Angular dev server..." -ForegroundColor Yellow
    $job2 = Start-Job -ScriptBlock { Set-Location "$using:PWD\frontend"; npm start }
    Set-Location ..
} else {
    Write-Host "ERROR: Node.js not found. Install Node.js first." -ForegroundColor Red
}

Write-Host ""
Write-Host "=== Setup Complete ===" -ForegroundColor Green
Write-Host "Backend:  http://localhost:${BACKEND_PORT} (auto-fallback if busy)" -ForegroundColor Cyan
Write-Host "Frontend: http://localhost:4200" -ForegroundColor Cyan
Write-Host "Ollama:   http://localhost:11434" -ForegroundColor Cyan
Write-Host "DB:       localhost:5432 (app/localdev)" -ForegroundColor Cyan
Write-Host ""
Write-Host "Login: admin@local.dev / admin123" -ForegroundColor Yellow
Write-Host ""
Write-Host "Press Ctrl+C to stop. Check backend logs for actual port." -ForegroundColor Gray

# Wait for jobs
Wait-Job $job1, $job2 6>$null

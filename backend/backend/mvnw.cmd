@echo off
where mvn >nul 2>nul
if %errorlevel% equ 0 (
  mvn %*
) else (
  echo Maven not found. Install Maven or use: mvn spring-boot:run
  echo See: https://maven.apache.org/install.html
  exit /b 1
)

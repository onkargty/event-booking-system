@echo off
setlocal

echo Starting Event Booking System...

set "MAVEN_HOME=%~dp0.tools\maven\maven-3.10.3"
if exist "%MAVEN_HOME%\bin\mvn.cmd" (
  set "PATH=%MAVEN_HOME%\bin;%PATH%"
)

if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
  echo Maven was not found. Install Maven or open the project in Spring Tools Suite.
  pause
  exit /b 1
)

if not exist "frontend\node_modules" (
  echo Installing frontend dependencies...
  pushd frontend
  call npm install
  popd
)

C:\Windows\System32\cmd.exe /c start "Event Booking Backend" /D "%~dp0backend" C:\Windows\System32\cmd.exe /k "call ""%MAVEN_HOME%\bin\mvn.cmd"" spring-boot:run -Dspring-boot.run.profiles=h2"
C:\Windows\System32\timeout.exe /t 8 /nobreak >nul
C:\Windows\System32\cmd.exe /c start "Event Booking Frontend" /D "%~dp0frontend" C:\Windows\System32\cmd.exe /k "npm run dev -- --host 0.0.0.0"

echo.
echo Frontend: http://localhost:5173
echo Backend:  http://localhost:8080
echo Swagger:  http://localhost:8080/swagger-ui/index.html
echo.
pause

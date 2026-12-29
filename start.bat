@echo off
setlocal

echo Starting Event Booking System...

set "MAVEN_HOME=%~dp0.tools\maven\maven-3.10.3"
if exist "%MAVEN_HOME%\bin\mvn.cmd" (
  set "MAVEN_COMMAND=%MAVEN_HOME%\bin\mvn.cmd"
)

if not defined MAVEN_COMMAND (
  where mvn.cmd >nul 2>nul
  if not errorlevel 1 set "MAVEN_COMMAND=mvn.cmd"
)

if not defined MAVEN_COMMAND (
  echo Apache Maven was not found. Install Maven and add it to PATH.
  pause
  exit /b 1
)

if not exist "%~dp0frontend\node_modules" (
  echo Installing frontend dependencies...
  pushd "%~dp0frontend"
  call npm install
  if errorlevel 1 (
    popd
    echo Frontend dependency installation failed.
    pause
    exit /b 1
  )
  popd
)

C:\Windows\System32\cmd.exe /c start "Event Booking Backend" /D "%~dp0backend" C:\Windows\System32\cmd.exe /k "call ""%MAVEN_COMMAND%"" spring-boot:run -Dspring-boot.run.profiles=h2"
C:\Windows\System32\timeout.exe /t 8 /nobreak >nul
C:\Windows\System32\cmd.exe /c start "Event Booking Frontend" /D "%~dp0frontend" C:\Windows\System32\cmd.exe /k "npm run dev -- --host 0.0.0.0"

echo.
echo Frontend: http://localhost:5173
echo Backend:  http://localhost:8080
echo Swagger:  http://localhost:8080/swagger-ui/index.html
echo.
pause

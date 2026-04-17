@echo off
title Lumiere Restaurant — Spring Boot
cd /d "%~dp0"
SET JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot
SET PROJ=%CD%

echo.
echo  ==========================================
echo   Lumiere Restaurant System
echo   http://localhost:8080
echo  ==========================================
echo.

:: Port 8080 kullanımdaysa otomatik kapat
FOR /F "tokens=5" %%P IN ('netstat -ano ^| findstr ":8080 " ^| findstr "LISTENING"') DO (
    echo  [i] Port 8080 kullanimda, kapatiliyor ^(PID: %%P^)...
    taskkill /F /PID %%P >nul 2>&1
)

"%JAVA_HOME%\bin\java" "-Dmaven.multiModuleProjectDirectory=%PROJ%" -cp "%PROJ%\.mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain spring-boot:run

pause

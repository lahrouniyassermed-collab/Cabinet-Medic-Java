@echo off
echo ========================================
echo   Cabinet Dentaire - Demarrage
echo ========================================
set JAVA_HOME=C:\Program Files\Java\jdk-25
set PATH=C:\maven\bin;%PATH%
cd /d "%~dp0"
mvn javafx:run
pause

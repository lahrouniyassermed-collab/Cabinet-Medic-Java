@echo off
echo ========================================
echo   Cabinet Dentaire - Demarrage
echo ========================================

REM Check for Maven in PATH
where mvn >nul 2>&1
if %ERRORLEVEL% == 0 (
    echo Maven trouve dans PATH
    mvn clean javafx:run
    goto end
)

REM Check for Maven in common locations
set MVN_PATHS=C:\Program Files\Maven\bin\mvn.cmd;C:\maven\bin\mvn.cmd;C:\tools\maven\bin\mvn.cmd

for %%p in (%MVN_PATHS%) do (
    if exist "%%p" (
        echo Maven trouve: %%p
        "%%p" clean javafx:run
        goto end
    )
)

echo.
echo ERREUR: Maven n'est pas installe ou introuvable.
echo.
echo Solutions:
echo  1. Installez Maven: https://maven.apache.org/download.cgi
echo  2. Ou ouvrez ce projet dans IntelliJ IDEA (Maven integre)
echo  3. Ou ouvrez dans Eclipse avec le plugin m2e
echo.
echo Pour IntelliJ IDEA:
echo  - File > Open > Selectionnez le dossier cabinet-dentaire
echo  - Clic droit sur pom.xml > Add as Maven Project
echo  - Run > Run 'MainApp'
echo.
pause

:end

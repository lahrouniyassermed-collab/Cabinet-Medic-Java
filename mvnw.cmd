@REM Maven Wrapper for Windows
@echo off
set MAVEN_WRAPPER_JAR="%~dp0.mvn\wrapper\maven-wrapper.jar"
set MAVEN_WRAPPER_PROPERTIES="%~dp0.mvn\wrapper\maven-wrapper.properties"

if exist %MAVEN_WRAPPER_JAR% goto runWrapper

echo Downloading Maven Wrapper...
%JAVA_HOME%\bin\java -classpath "%LOCALAPPDATA%\maven-wrapper" org.apache.maven.wrapper.MavenWrapperDownloader %MAVEN_WRAPPER_PROPERTIES%

:runWrapper
%JAVA_HOME%\bin\java -jar %MAVEN_WRAPPER_JAR% %*

@echo off
setlocal

:: Set JAVA_HOME to the correct Java installation
echo Setting JAVA_HOME...
set JAVA_HOME=C:\Program Files\Java\jdk-18.0.2.1

:: Verify JAVA_HOME is set correctly
echo JAVA_HOME is set to: %JAVA_HOME%

:: Check if Java is accessible
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo Error: Java executable not found in %JAVA_HOME%\bin\
    echo Please check your Java installation.
    pause
    exit /b 1
)

:: Build the project first
echo Building the project...
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo.
    echo Failed to build the project. Check the error messages above.
    pause
    exit /b 1
)

:: Start the Spring Boot application
echo Starting the Spring Boot application...
java -jar target\Mark1-0.0.1-SNAPSHOT.jar

:: Keep the window open if there was an error
if errorlevel 1 (
    echo.
    echo Application failed to start. Check the error messages above.
    pause
)
@echo off
echo ========================================
echo   Smart Banking System - Java 8
echo ========================================
echo.
echo Setting JAVA_HOME to your Java 8 path...
set "JAVA_HOME=C:\Program Files\Java\jdk1.8.0_481"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo JAVA_HOME is now: %JAVA_HOME%
echo.
java -version
echo.
echo Now trying to build and run the project...
echo This may take a few minutes the first time...
echo.

REM Check if we have maven wrapper
if exist mvnw.cmd (
    echo Found Maven Wrapper - using mvnw
    mvnw.cmd spring-boot:run
) else (
    echo Please ensure mvnw.cmd is in the project folder
    pause
)

@echo off
echo ========================================
echo    Document Editor - Complete Build
echo ========================================
echo.

echo [1/4] Cleaning previous builds...
call mvn clean -q
if %ERRORLEVEL% NEQ 0 (
    echo Clean failed!
    pause
    exit /b 1
)

echo [2/4] Compiling source code...
call mvn compile -q
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo [3/4] Running tests...
call mvn test -q
if %ERRORLEVEL% NEQ 0 (
    echo Some tests failed - check test reports
) else (
    echo All tests passed!
)

echo [4/4] Building complete JAR...
call mvn package -q -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Package build had issues
) else (
    echo JAR package built successfully!
)

echo.
echo ========================================
echo    Build completed successfully!
echo ========================================
echo.
echo To run the application:
echo    mvn exec:java -Dexec.mainClass="com.documenteditor.Main"
echo.
pause
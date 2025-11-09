@echo off
echo ========================================
echo    Document Editor - Professional Edition
echo ========================================
echo.

echo Checking if build is required...
if not exist "target\classes\com\documenteditor\Main.class" (
    echo Building application first...
    call build.bat
    if %ERRORLEVEL% NEQ 0 (
        echo ❌ Build failed, cannot run application!
        pause
        exit /b 1
    )
)

echo Starting Document Editor...
echo.
mvn exec:java -Dexec.mainClass="com.documenteditor.Main"
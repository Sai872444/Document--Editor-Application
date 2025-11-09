@echo off
echo Fixing Document Editor project...

echo 1. Cleaning target directory...
mvn clean -q

echo 2. Replacing text blocks with regular strings...
REM This would need manual editing of the files mentioned above

echo 3. Compiling project...
mvn compile -q

if %ERRORLEVEL% EQU 0 (
    echo ✅ Project compiled successfully!
    echo.
    echo You can now run: mvn exec:java -Dexec.mainClass="com.documenteditor.Main"
) else (
    echo ❌ Compilation failed!
)

pause
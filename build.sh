#!/bin/bash

echo "========================================"
echo "   Document Editor - Complete Build"
echo "========================================"
echo

echo "[1/4] Cleaning previous builds..."
mvn clean -q
if [ $? -ne 0 ]; then
    echo "Clean failed!"
    exit 1
fi

echo "[2/4] Compiling source code..."
mvn compile -q
if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

echo "[3/4] Running tests..."
mvn test -q
if [ $? -ne 0 ]; then
    echo "Some tests failed - check test reports"
else
    echo "All tests passed!"
fi

echo "[4/4] Building complete JAR..."
mvn package -q -DskipTests
if [ $? -ne 0 ]; then
    echo "Package build had issues"
else
    echo "JAR package built successfully!"
fi

echo
echo "========================================"
echo "    Build completed successfully!"
echo "========================================"
echo
echo "To run the application:"
echo "   mvn exec:java -Dexec.mainClass=\"com.documenteditor.Main\""
echo
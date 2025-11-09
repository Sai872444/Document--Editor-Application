#!/bin/bash

echo "========================================"
echo "   Document Editor - Professional Edition"
echo "========================================"
echo

echo "Checking if build is required..."
if [ ! -f "target/classes/com/documenteditor/Main.class" ]; then
    echo "Building application first..."
    ./build.sh
    if [ $? -ne 0 ]; then
        echo "❌ Build failed, cannot run application!"
        exit 1
    fi
fi

echo "Starting Document Editor..."
echo
mvn exec:java -Dexec.mainClass="com.documenteditor.Main"
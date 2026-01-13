#!/bin/bash

echo "Starting Car Rental System Backend..."
echo ""

echo "Checking Java installation..."
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH"
    exit 1
fi
java -version

echo ""
echo "Starting Spring Boot application with Gradle..."
echo "Backend will be available at http://localhost:8080"
echo ""
chmod +x gradlew
./gradlew bootRun

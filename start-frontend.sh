#!/bin/bash

echo "Starting Car Rental System Frontend..."
echo ""

if [ ! -d "frontend/node_modules" ]; then
    echo "Installing dependencies..."
    cd frontend
    npm install
    if [ $? -ne 0 ]; then
        echo "ERROR: Failed to install dependencies"
        exit 1
    fi
    cd ..
fi

echo ""
echo "Starting React development server..."
echo "Frontend will be available at http://localhost:3000"
echo ""
cd frontend
npm start

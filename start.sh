#!/bin/bash

echo "🚀 Starting Database Chatbot..."
echo "📋 Prerequisites:"
echo "   - Java 17+ installed"
echo "   - Maven installed"
echo "   - MongoDB connection configured in application.properties"
echo "   - Local LLM (Ollama) running on localhost:11434"
echo ""

echo "🔨 Building the application..."
mvn clean compile

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    echo ""
    echo "🌐 Starting the application..."
    echo "📱 Web UI will be available at: http://localhost:8080"
    echo "🔌 API endpoints available at: http://localhost:8080/api"
    echo ""
    echo "Press Ctrl+C to stop the application"
    echo ""
    
    mvn spring-boot:run
else
    echo "❌ Build failed! Please check the error messages above."
    exit 1
fi



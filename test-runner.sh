#!/bin/bash

# Test runner script for Iceberg REST Catalog

echo "🚀 Running Iceberg REST Catalog Tests"
echo "===================================="

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed or not in PATH"
    exit 1
fi

echo "✅ Maven found: $(mvn -version | head -n 1)"

# Clean and compile
echo ""
echo "📦 Cleaning and compiling project..."
mvn clean compile -q
if [ $? -eq 0 ]; then
    echo "✅ Compilation successful"
else
    echo "❌ Compilation failed"
    exit 1
fi

# Run unit tests
echo ""
echo "🧪 Running unit tests..."
mvn test -Dtest=CatalogServiceTest -q
if [ $? -eq 0 ]; then
    echo "✅ CatalogService tests passed"
else
    echo "❌ CatalogService tests failed"
    exit 1
fi

# Run integration tests
echo ""
echo "🔧 Running integration tests..."
mvn test -Dtest=IntegrationTestDemo -q
if [ $? -eq 0 ]; then
    echo "✅ Integration tests passed"
else
    echo "❌ Integration tests failed"
    exit 1
fi

# Run controller tests
echo ""
echo "🌐 Running controller tests..."
mvn test -Dtest=CatalogControllerTest -q
if [ $? -eq 0 ]; then
    echo "✅ Controller tests passed"
else
    echo "❌ Controller tests failed"
    exit 1
fi

# Run all tests with coverage
echo ""
echo "📊 Running all tests with detailed output..."
mvn test

if [ $? -eq 0 ]; then
    echo ""
    echo "🎉 All tests passed successfully!"
    echo ""
    echo "📋 Test Summary:"
    echo "  - Unit Tests: ✅ CatalogServiceTest"
    echo "  - Integration Tests: ✅ IntegrationTestDemo"
    echo "  - Controller Tests: ✅ CatalogControllerTest"
    echo ""
    echo "🏗️  The Iceberg REST Catalog is ready for development!"
else
    echo ""
    echo "❌ Some tests failed. Check the output above for details."
    exit 1
fi
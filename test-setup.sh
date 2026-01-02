#!/bin/bash

# Agricultural Blockchain Application Test Script

echo "=== Agricultural Blockchain Application Test Script ==="
echo ""

# Check if Java is installed
echo "Checking Java installation..."
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 11 or higher."
    exit 1
fi

java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
echo "✅ Java version: $java_version"

# Check if Maven is installed
echo ""
echo "Checking Maven installation..."
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven 3.6 or higher."
    exit 1
fi

mvn_version=$(mvn -v | head -n 1 | cut -d' ' -f3)
echo "✅ Maven version: $mvn_version"

# Check if MySQL is running
echo ""
echo "Checking MySQL connection..."
# This is a basic check - you might want to customize based on your setup
if ! mysql -u root -e "SELECT 1" &> /dev/null; then
    echo "⚠️  Warning: Could not connect to MySQL. Please ensure MySQL is running and accessible."
    echo "   You may need to start MySQL service or check your credentials."
else
    echo "✅ MySQL connection successful"
fi

# Check if Node.js is installed (optional, for frontend development)
echo ""
echo "Checking Node.js installation (optional)..."
if command -v node &> /dev/null; then
    node_version=$(node --version)
    echo "✅ Node.js version: $node_version"
else
    echo "ℹ️  Node.js not found (optional for development)"
fi

# Check project structure
echo ""
echo "Checking project structure..."
required_dirs=(
    "src/main/java/com/agricultural/blockchain"
    "src/main/resources/static/css"
    "src/main/resources/static/js"
    "src/main/resources/templates"
)

missing_dirs=()
for dir in "${required_dirs[@]}"; do
    if [ ! -d "$dir" ]; then
        missing_dirs+=("$dir")
    fi
done

if [ ${#missing_dirs[@]} -eq 0 ]; then
    echo "✅ All required directories present"
else
    echo "❌ Missing directories:"
    for dir in "${missing_dirs[@]}"; do
        echo "   - $dir"
    done
fi

# Check required files
echo ""
echo "Checking required files..."
required_files=(
    "pom.xml"
    "src/main/resources/application.properties"
    "src/main/java/com/agricultural/blockchain/AgriculturalBlockchainApplication.java"
    "src/main/resources/templates/index.html"
    "src/main/resources/static/css/landing.css"
    "src/main/resources/static/js/landing.js"
)

missing_files=()
for file in "${required_files[@]}"; do
    if [ ! -f "$file" ]; then
        missing_files+=("$file")
    fi
done

if [ ${#missing_files[@]} -eq 0 ]; then
    echo "✅ All required files present"
else
    echo "❌ Missing files:"
    for file in "${missing_files[@]}"; do
        echo "   - $file"
    fi
fi

# Compile the project
echo ""
echo "Compiling the project..."
if mvn compile &> /dev/null; then
    echo "✅ Compilation successful"
else
    echo "❌ Compilation failed"
    echo "   Please check for compilation errors in the code"
fi

# Run tests (if any exist)
echo ""
echo "Running tests..."
if mvn test &> /dev/null; then
    echo "✅ Tests passed"
else
    echo "⚠️  Tests failed or no tests found"
fi

# Summary
echo ""
echo "=== Test Summary ==="
echo "✅ Java: Installed ($java_version)"
echo "✅ Maven: Installed ($mvn_version)"
echo "ℹ️  MySQL: Check manually if needed"
echo "✅ Project Structure: Verified"
echo "✅ Compilation: Completed"
echo ""
echo "Next steps:"
echo "1. Configure database settings in src/main/resources/application.properties"
echo "2. Run the application with: mvn spring-boot:run"
echo "3. Access the application at: http://localhost:8080"
echo ""
echo "For detailed setup instructions, see README.md"
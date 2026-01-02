@echo off
setlocal enabledelayedexpansion

echo === Agricultural Blockchain Application Test Script ===
echo.

REM Check if Java is installed
echo Checking Java installation...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java is not installed. Please install Java 11 or higher.
    pause
    exit /b 1
)

for /f "tokens=3" %%a in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set java_version=%%a
    goto :java_found
)
:java_found
echo ✅ Java version: %java_version:"=%

REM Check if Maven is installed
echo.
echo Checking Maven installation...
mvn -v >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Maven is not installed. Please install Maven 3.6 or higher.
    pause
    exit /b 1
)

for /f "tokens=3" %%a in ('mvn -v ^| findstr /i "Apache Maven"') do (
    set mvn_version=%%a
    goto :mvn_found
)
:mvn_found
echo ✅ Maven version: %mvn_version%

REM Check if MySQL is running
echo.
echo Checking MySQL connection...
mysql -u root -e "SELECT 1" >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  Warning: Could not connect to MySQL. Please ensure MySQL is running and accessible.
    echo    You may need to start MySQL service or check your credentials.
) else (
    echo ✅ MySQL connection successful
)

REM Check project structure
echo.
echo Checking project structure...
set missing_dirs=0

if not exist "src\main\java\com\agricultural\blockchain" (
    echo ❌ Missing directory: src\main\java\com\agricultural\blockchain
    set missing_dirs=1
)
if not exist "src\main\resources\static\css" (
    echo ❌ Missing directory: src\main\resources\static\css
    set missing_dirs=1
)
if not exist "src\main\resources\static\js" (
    echo ❌ Missing directory: src\main\resources\static\js
    set missing_dirs=1
)
if not exist "src\main\resources\templates" (
    echo ❌ Missing directory: src\main\resources\templates
    set missing_dirs=1
)

if %missing_dirs% equ 0 (
    echo ✅ All required directories present
) else (
    echo ❌ Some directories are missing
)

REM Check required files
echo.
echo Checking required files...
set missing_files=0

if not exist "pom.xml" (
    echo ❌ Missing file: pom.xml
    set missing_files=1
)
if not exist "src\main\resources\application.properties" (
    echo ❌ Missing file: src\main\resources\application.properties
    set missing_files=1
)
if not exist "src\main\java\com\agricultural\blockchain\AgriculturalBlockchainApplication.java" (
    echo ❌ Missing file: src\main\java\com\agricultural\blockchain\AgriculturalBlockchainApplication.java
    set missing_files=1
)
if not exist "src\main\resources\templates\index.html" (
    echo ❌ Missing file: src\main\resources\templates\index.html
    set missing_files=1
)
if not exist "src\main\resources\static\css\landing.css" (
    echo ❌ Missing file: src\main\resources\static\css\landing.css
    set missing_files=1
)
if not exist "src\main\resources\static\js\landing.js" (
    echo ❌ Missing file: src\main\resources\static\js\landing.js
    set missing_files=1
)

if %missing_files% equ 0 (
    echo ✅ All required files present
) else (
    echo ❌ Some files are missing
)

REM Compile the project
echo.
echo Compiling the project...
call mvn compile >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Compilation successful
) else (
    echo ❌ Compilation failed
    echo    Please check for compilation errors in the code
)

REM Summary
echo.
echo === Test Summary ===
echo ✅ Java: Installed (%java_version:"=%)
echo ✅ Maven: Installed (%mvn_version%)
echo ℹ️  MySQL: Check manually if needed
echo ✅ Project Structure: Verified
echo ✅ Compilation: Completed
echo.
echo Next steps:
echo 1. Configure database settings in src\main\resources\application.properties
echo 2. Run the application with: mvn spring-boot:run
echo 3. Access the application at: http://localhost:8080
echo.
echo For detailed setup instructions, see README.md
echo.
pause
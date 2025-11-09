# PowerShell Script to Install Java and Maven Prerequisites
# Run this script as Administrator

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Travel Automation Framework Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if running as Administrator
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)

if (-not $isAdmin) {
    Write-Host "WARNING: This script should be run as Administrator for PATH modifications" -ForegroundColor Yellow
    Write-Host "Right-click PowerShell and select 'Run as Administrator'" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "Press Enter to continue anyway or Ctrl+C to exit"
}

# Function to add to PATH
function Add-ToPath {
    param($PathToAdd)

    $currentPath = [Environment]::GetEnvironmentVariable("Path", "Machine")
    if ($currentPath -notlike "*$PathToAdd*") {
        Write-Host "Adding $PathToAdd to System PATH..." -ForegroundColor Green
        [Environment]::SetEnvironmentVariable("Path", "$currentPath;$PathToAdd", "Machine")
        $env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path", "User")
    } else {
        Write-Host "$PathToAdd already in PATH" -ForegroundColor Yellow
    }
}

# Check Java
Write-Host "Step 1: Checking Java Installation..." -ForegroundColor Cyan
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    Write-Host "Java is installed: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "Java is NOT installed" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please install Java manually:" -ForegroundColor Yellow
    Write-Host "1. Visit: https://adoptium.net/temurin/releases/" -ForegroundColor White
    Write-Host "2. Download: Windows x64 JDK 11 (LTS) MSI installer" -ForegroundColor White
    Write-Host "3. Run the installer" -ForegroundColor White
    Write-Host "4. After installation, set JAVA_HOME:" -ForegroundColor White
    Write-Host "   - Windows Key + 'Environment Variables'" -ForegroundColor White
    Write-Host "   - System Variables -> New" -ForegroundColor White
    Write-Host "   - Name: JAVA_HOME" -ForegroundColor White
    Write-Host "   - Value: C:\Program Files\Eclipse Adoptium\jdk-11.x.x.x-hotspot" -ForegroundColor White
    Write-Host "   - Edit PATH -> Add: %JAVA_HOME%\bin" -ForegroundColor White
    Write-Host ""
    Read-Host "Press Enter after installing Java"
}

# Check Maven
Write-Host ""
Write-Host "Step 2: Checking Maven Installation..." -ForegroundColor Cyan
try {
    $mavenVersion = mvn -version 2>&1 | Select-String "Apache Maven"
    Write-Host "Maven is installed: $mavenVersion" -ForegroundColor Green
} catch {
    Write-Host "Maven is NOT installed" -ForegroundColor Red
    Write-Host ""
    Write-Host "MAVEN INSTALLATION INSTRUCTIONS:" -ForegroundColor Yellow
    Write-Host "=================================" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Option 1 - MANUAL INSTALLATION (Recommended):" -ForegroundColor Cyan
    Write-Host "1. Download Maven:" -ForegroundColor White
    Write-Host "   Visit: https://maven.apache.org/download.cgi" -ForegroundColor White
    Write-Host "   Download: apache-maven-3.9.x-bin.zip" -ForegroundColor White
    Write-Host ""
    Write-Host "2. Extract Maven:" -ForegroundColor White
    Write-Host "   Extract to: C:\Program Files\Apache\Maven\" -ForegroundColor White
    Write-Host "   Final path: C:\Program Files\Apache\Maven\apache-maven-3.9.x\" -ForegroundColor White
    Write-Host ""
    Write-Host "3. Set Environment Variables:" -ForegroundColor White
    Write-Host "   a) Press Windows Key + type 'Environment Variables'" -ForegroundColor White
    Write-Host "   b) Click 'Edit the system environment variables'" -ForegroundColor White
    Write-Host "   c) Click 'Environment Variables' button" -ForegroundColor White
    Write-Host "   d) Under 'System variables', click 'New'" -ForegroundColor White
    Write-Host "      - Variable name: MAVEN_HOME" -ForegroundColor White
    Write-Host "      - Variable value: C:\Program Files\Apache\Maven\apache-maven-3.9.x" -ForegroundColor White
    Write-Host "   e) Find 'Path' in System variables, click 'Edit'" -ForegroundColor White
    Write-Host "   f) Click 'New' and add: %MAVEN_HOME%\bin" -ForegroundColor White
    Write-Host "   g) Click OK on all windows" -ForegroundColor White
    Write-Host ""
    Write-Host "Option 2 - USING CHOCOLATEY (If you have it installed):" -ForegroundColor Cyan
    Write-Host "   choco install maven" -ForegroundColor White
    Write-Host ""
}

Write-Host ""
Write-Host "Step 3: Checking Chrome Browser..." -ForegroundColor Cyan
$chromePath = "C:\Program Files\Google\Chrome\Application\chrome.exe"
if (Test-Path $chromePath) {
    Write-Host "Chrome is installed" -ForegroundColor Green
} else {
    Write-Host "Chrome not found at default location" -ForegroundColor Yellow
    Write-Host "If not installed, download from: https://www.google.com/chrome/" -ForegroundColor White
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "NEXT STEPS:" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "After installing Java and Maven:" -ForegroundColor Yellow
Write-Host "1. CLOSE this PowerShell window" -ForegroundColor White
Write-Host "2. Open a NEW PowerShell window" -ForegroundColor White
Write-Host "3. Verify installations:" -ForegroundColor White
Write-Host "   java -version" -ForegroundColor Gray
Write-Host "   mvn -version" -ForegroundColor Gray
Write-Host "4. Navigate to project:" -ForegroundColor White
Write-Host "   cd 'D:\my folder\scratch\TravelAutomationFramework'" -ForegroundColor Gray
Write-Host "5. Run tests:" -ForegroundColor White
Write-Host "   mvn test" -ForegroundColor Gray
Write-Host ""

Read-Host "Press Enter to exit"

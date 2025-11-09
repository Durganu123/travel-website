# PowerShell Script to Fix Maven Dependencies and Run Tests

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Fixing Maven Dependencies" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# Step 1: Clean corrupted Maven cache
Write-Host "`nStep 1: Cleaning Maven local repository cache..." -ForegroundColor Yellow
$mavenRepo = "$env:USERPROFILE\.m2\repository\com\github\docker-java"
if (Test-Path $mavenRepo) {
    Write-Host "Removing corrupted docker-java cache..." -ForegroundColor Yellow
    Remove-Item -Path $mavenRepo -Recurse -Force
    Write-Host "Cache cleaned successfully!" -ForegroundColor Green
} else {
    Write-Host "No corrupted cache found." -ForegroundColor Green
}

# Step 2: Clean project
Write-Host "`nStep 2: Cleaning project..." -ForegroundColor Yellow
mvn clean

# Step 3: Install dependencies
Write-Host "`nStep 3: Installing dependencies..." -ForegroundColor Yellow
mvn install -DskipTests

# Step 4: Run tests
Write-Host "`nStep 4: Running tests..." -ForegroundColor Yellow
mvn test

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Process Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

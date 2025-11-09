# Setup Guide for Travel Automation Framework

## Prerequisites Installation

### Step 1: Install Java JDK

1. **Download Java JDK 11 or higher:**
   - Visit: https://adoptium.net/temurin/releases/
   - Select: Windows, x64, JDK 11 (LTS) or higher
   - Download the `.msi` installer

2. **Install Java:**
   - Run the downloaded `.msi` file
   - Follow the installation wizard
   - **Note the installation path** (usually `C:\Program Files\Eclipse Adoptium\jdk-11.x.x.x-hotspot\`)

3. **Set JAVA_HOME Environment Variable:**
   - Press `Windows + X` → Select "System"
   - Click "Advanced system settings" (on the right)
   - Click "Environment Variables" button
   - Under "System variables", click "New"
     - Variable name: `JAVA_HOME`
     - Variable value: `C:\Program Files\Eclipse Adoptium\jdk-11.x.x.x-hotspot` (your actual path)
   - Click OK

4. **Add Java to PATH:**
   - In "System variables", find and select "Path"
   - Click "Edit"
   - Click "New"
   - Add: `%JAVA_HOME%\bin`
   - Click OK on all windows

5. **Verify Installation:**
   - Open NEW PowerShell window (important!)
   - Run: `java -version`
   - You should see Java version information

### Step 2: Install Apache Maven

1. **Download Maven:**
   - Visit: https://maven.apache.org/download.cgi
   - Download: `apache-maven-3.9.x-bin.zip` (Binary zip archive)

2. **Extract Maven:**
   - Extract the downloaded zip to `C:\Program Files\Apache\Maven`
   - Final path should be: `C:\Program Files\Apache\Maven\apache-maven-3.9.x\`

3. **Set MAVEN_HOME Environment Variable:**
   - Press `Windows + X` → Select "System"
   - Click "Advanced system settings"
   - Click "Environment Variables"
   - Under "System variables", click "New"
     - Variable name: `MAVEN_HOME`
     - Variable value: `C:\Program Files\Apache\Maven\apache-maven-3.9.x` (your actual path)
   - Click OK

4. **Add Maven to PATH:**
   - In "System variables", find and select "Path"
   - Click "Edit"
   - Click "New"
   - Add: `%MAVEN_HOME%\bin`
   - Click OK on all windows

5. **Verify Installation:**
   - Open NEW PowerShell window
   - Run: `mvn -version`
   - You should see Maven version information

### Step 3: Verify Chrome Browser

- Ensure Google Chrome is installed
- If not, download from: https://www.google.com/chrome/

## Running the Tests

### After Installation:

1. **Open NEW PowerShell window** (to load new PATH variables)

2. **Navigate to project:**
   ```powershell
   cd "D:\my folder\scratch\TravelAutomationFramework"
   ```

3. **Install dependencies:**
   ```powershell
   mvn clean install -DskipTests
   ```

4. **Run all tests:**
   ```powershell
   mvn test
   ```

5. **Run specific test:**
   ```powershell
   mvn test -Dtest=FlightBookingTest#testFlightSearch
   ```

## Alternative: Using IDE (Recommended for Beginners)

### Using IntelliJ IDEA Community (FREE):

1. **Download:** https://www.jetbrains.com/idea/download/
2. **Install IntelliJ IDEA Community Edition**
3. **Open Project:**
   - Launch IntelliJ
   - Click "Open"
   - Select `D:\my folder\scratch\TravelAutomationFramework` folder
4. **Wait for Dependencies:**
   - IntelliJ will automatically download Maven and dependencies
   - Watch the progress bar at the bottom
5. **Run Tests:**
   - Navigate to `src/test/resources/testng.xml`
   - Right-click → "Run 'testng.xml'"

### Using Eclipse:

1. **Download:** https://www.eclipse.org/downloads/
2. **Install Eclipse IDE for Java Developers**
3. **Import Project:**
   - File → Import → Maven → Existing Maven Projects
   - Browse to `D:\my folder\scratch\TravelAutomationFramework`
   - Click Finish
4. **Run Tests:**
   - Right-click `testng.xml`
   - Run As → TestNG Suite

## Troubleshooting

### "mvn not recognized"
- Ensure you opened a NEW PowerShell window after setting PATH
- Verify PATH contains `%MAVEN_HOME%\bin`
- Run: `$env:Path` to check current PATH

### "JAVA_HOME not set"
- Set JAVA_HOME as described above
- Point to JDK folder, not bin folder

### Tests fail with "ChromeDriver not found"
- Ensure Chrome browser is installed
- WebDriverManager will auto-download ChromeDriver on first run

### Element not found errors
- Website structure may have changed
- Check your internet connection
- MakeMyTrip may show popups - framework handles common ones

## Quick Reference Commands

```powershell
# Check installations
java -version
mvn -version

# Clean and install
mvn clean install

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=FlightBookingTest

# Run specific test method
mvn test -Dtest=FlightBookingTest#testFlightSearch

# Skip tests during install
mvn clean install -DskipTests
```

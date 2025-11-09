package com.travel.base;

import com.travel.utils.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

public class BaseTest {

    protected WebDriver driver;
    protected ConfigReader configReader;

    @BeforeMethod
    public void setUp() {
        configReader = new ConfigReader();
        driver = initializeDriver(configReader.getBrowser());
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60)); // Increased to 60 seconds

        String testSite = configReader.getTestSite();
        String baseUrl = configReader.getBaseUrl();

        System.out.println("========================================");
        System.out.println("Test Site: " + testSite.toUpperCase());
        System.out.println("========================================");
        System.out.println("Loading website: " + baseUrl);

        try {
            driver.get(baseUrl);
            System.out.println("Website loaded successfully");
        } catch (org.openqa.selenium.TimeoutException e) {
            System.out.println("WARNING: Page load timeout occurred.");
            System.out.println("Continuing anyway - page may have partially loaded...");
            // Continue anyway - the page might be usable even if not fully loaded
        }

        // Wait a bit for any JavaScript to settle
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private WebDriver initializeDriver(String browser) {
        WebDriver driver = null;

        switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();

                System.out.println("Configuring Chrome with ENHANCED anti-bot detection measures...");

                // OPTIONAL: Use real browser profile (uncomment to enable)
                // String userDataDir = "C:/Users/YourUsername/AppData/Local/Google/Chrome/User Data";
                // String profileDirectory = "Profile 1";
                // chromeOptions.addArguments("--user-data-dir=" + userDataDir);
                // chromeOptions.addArguments("--profile-directory=" + profileDirectory);
                // System.out.println("Using real browser profile for better stealth");

                // Anti-bot detection measures
                chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                chromeOptions.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
                chromeOptions.setExperimentalOption("useAutomationExtension", false);

                // Additional stealth options
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--disable-popup-blocking");
                chromeOptions.addArguments("--start-maximized");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-infobars");
                chromeOptions.addArguments("--disable-extensions");

                // Additional privacy/fingerprint options
                chromeOptions.addArguments("--disable-web-security");
                chromeOptions.addArguments("--disable-features=IsolateOrigins,site-per-process");
                chromeOptions.addArguments("--lang=en-US,en;q=0.9");

                // Set realistic user agent
                chromeOptions.addArguments("user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/142.0.0.0 Safari/537.36");

                // Set preferences to appear more like a real browser
                java.util.Map<String, Object> prefs = new java.util.HashMap<>();
                prefs.put("credentials_enable_service", false);
                prefs.put("profile.password_manager_enabled", false);
                chromeOptions.setExperimentalOption("prefs", prefs);

                driver = new ChromeDriver(chromeOptions);

                // Enhanced JavaScript injection to hide automation
                String stealthScript =
                    "Object.defineProperty(navigator, 'webdriver', {get: () => undefined});" +
                    "Object.defineProperty(navigator, 'plugins', {get: () => [1, 2, 3, 4, 5]});" +
                    "Object.defineProperty(navigator, 'languages', {get: () => ['en-US', 'en']});" +
                    "window.chrome = {runtime: {}};" +
                    "Object.defineProperty(navigator, 'permissions', {get: () => ({query: () => Promise.resolve({state: 'granted'})})});";

                ((ChromeDriver) driver).executeCdpCommand("Page.addScriptToEvaluateOnNewDocument",
                    java.util.Map.of("source", stealthScript));

                System.out.println("Enhanced stealth mode configured");

                break;

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver();
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
                break;

            default:
                throw new IllegalArgumentException("Browser type not supported: " + browser);
        }

        return driver;
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

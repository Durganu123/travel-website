package com.travel.base;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Set;

public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        PageFactory.initElements(driver, this);
    }

    protected void clickElement(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element));
        element.click();
    }

    protected void sendKeys(WebElement element, String text) {
        wait.until(ExpectedConditions.visibilityOf(element));
        element.clear();
        element.sendKeys(text);
    }

    protected void waitForElementToBeVisible(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
    }

    protected void waitForElementToBeClickable(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    protected void waitForElementToBePresent(By locator) {
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected void scrollToElement(WebElement element) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void clickUsingJS(WebElement element) {
        try {
            // Simulate mouse movement before click (more human-like)
            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(driver);
            actions.moveToElement(element).perform();
            Thread.sleep(100 + new java.util.Random().nextInt(200)); // Random 100-300ms pause
        } catch (Exception e) {
            // Ignore if mouse movement fails
        }

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", element);
    }

    protected String getText(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
        return element.getText();
    }

    protected boolean isElementDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void switchToNewTab() {
        String originalWindow = driver.getWindowHandle();
        Set<String> allWindows = driver.getWindowHandles();
        for (String windowHandle : allWindows) {
            if (!windowHandle.equals(originalWindow)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }
    }

    public void openNewTab(String url) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.open('" + url + "', '_blank');");
    }

    protected void waitForPageLoad() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    protected void waitForPageLoad(int milliseconds) {
        try {
            // Add random variation to make timing more human-like (±20%)
            int variation = (int) (milliseconds * 0.2);
            int randomWait = milliseconds + (new java.util.Random().nextInt(variation * 2) - variation);
            Thread.sleep(Math.max(100, randomWait)); // Minimum 100ms
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    protected boolean waitForUrlContains(String urlFragment) {
        try {
            return wait.until(ExpectedConditions.urlContains(urlFragment));
        } catch (Exception e) {
            return false;
        }
    }

    protected void closeAllPopups() {
        try {
            System.out.println("Attempting to close any popups...");

            // Try multiple strategies to find and close popups
            List<String> closeButtonLocators = List.of(
                "//span[@data-cy='closeModal']",
                "//span[contains(@class,'commonModal__close')]",
                "//button[contains(@class,'close')]"
            );

            for (String locator : closeButtonLocators) {
                try {
                    List<WebElement> closeButtons = driver.findElements(By.xpath(locator));
                    System.out.println("  Found " + closeButtons.size() + " close buttons with locator: " + locator);

                    for (WebElement closeBtn : closeButtons) {
                        try {
                            if (closeBtn.isDisplayed()) {
                                System.out.println("  >> Clicking close button");
                                clickUsingJS(closeBtn);
                                waitForPageLoad(1000);
                                System.out.println("  >> Popup closed successfully");
                                return; // Exit after closing first popup
                            }
                        } catch (Exception e) {
                            // Ignore if button not clickable
                        }
                    }
                } catch (Exception e) {
                    // Try next locator
                }
            }
            System.out.println("No visible popups found to close");
        } catch (Exception e) {
            System.out.println("No popups to close: " + e.getMessage());
        }
    }
}

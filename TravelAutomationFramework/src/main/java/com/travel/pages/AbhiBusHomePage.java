package com.travel.pages;

import com.travel.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class AbhiBusHomePage extends BasePage {

    // Source field locators
    @FindBy(xpath = "//input[@placeholder='Leaving From']")
    private WebElement sourceInput;

    @FindBy(xpath = "//div[contains(@class,'form-control')]//input[@placeholder='Leaving From']")
    private WebElement sourceInputAlt;

    // Destination field locators
    @FindBy(xpath = "//input[@placeholder='Going To']")
    private WebElement destinationInput;

    @FindBy(xpath = "//div[contains(@class,'form-control')]//input[@placeholder='Going To']")
    private WebElement destinationInputAlt;

    // Date field locators
    @FindBy(xpath = "//input[@placeholder='Onward Journey Date']")
    private WebElement dateInput;

    // Search button
    @FindBy(xpath = "//a[contains(@class,'btn-search')] | //a[contains(.,'Search')] | //button[contains(.,'Search')]")
    private WebElement searchButton;

    public AbhiBusHomePage(WebDriver driver) {
        super(driver);
    }

    public void enterSource(String city) {
        try {
            System.out.println("Entering source city: " + city);
            waitForPageLoad(2000);

            // Try clicking the container first to activate the field
            try {
                WebElement container = driver.findElement(
                    By.xpath("//div[contains(@class,'form-control')]//input[@placeholder='Leaving From']/ancestor::div[contains(@class,'form-control')]")
                );
                clickUsingJS(container);
                System.out.println("  >> Clicked source container");
                waitForPageLoad(500);
            } catch (Exception e) {
                System.out.println("  >> Container click failed, trying direct input");
            }

            // Click and enter text
            waitForElementToBeClickable(sourceInput);
            clickUsingJS(sourceInput);
            waitForPageLoad(500);

            sourceInput.clear();
            sourceInput.sendKeys(city);
            System.out.println("  >> Typed: " + city);
            waitForPageLoad(2000);

            // Look for and click suggestions
            try {
                List<WebElement> suggestions = driver.findElements(
                    By.xpath("//li[contains(@class,'select-hover')] | //li[contains(@class,'search-result')] | //div[contains(@class,'suggestion')]//li")
                );

                System.out.println("  >> Found " + suggestions.size() + " suggestions");

                if (suggestions.size() > 0) {
                    // Click first suggestion
                    clickUsingJS(suggestions.get(0));
                    System.out.println("  >> Source city selected from dropdown: " + city);
                } else {
                    // No suggestions, press Tab to move to next field
                    sourceInput.sendKeys(Keys.TAB);
                    System.out.println("  >> No suggestions, moved to next field");
                }
            } catch (Exception e) {
                System.out.println("  >> Suggestion selection failed: " + e.getMessage());
                sourceInput.sendKeys(Keys.TAB);
            }

            waitForPageLoad(1000);

        } catch (Exception e) {
            System.out.println("Error entering source: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void enterDestination(String city) {
        try {
            System.out.println("Entering destination city: " + city);
            waitForPageLoad(1000);

            // Try clicking the container first to activate the field
            try {
                WebElement container = driver.findElement(
                    By.xpath("//div[contains(@class,'form-control')]//input[@placeholder='Going To']/ancestor::div[contains(@class,'form-control')]")
                );
                clickUsingJS(container);
                System.out.println("  >> Clicked destination container");
                waitForPageLoad(500);
            } catch (Exception e) {
                System.out.println("  >> Container click failed, trying direct input");
            }

            // Click and enter text
            waitForElementToBeClickable(destinationInput);
            clickUsingJS(destinationInput);
            waitForPageLoad(500);

            destinationInput.clear();
            destinationInput.sendKeys(city);
            System.out.println("  >> Typed: " + city);
            waitForPageLoad(2000);

            // Look for and click suggestions
            try {
                List<WebElement> suggestions = driver.findElements(
                    By.xpath("//li[contains(@class,'select-hover')] | //li[contains(@class,'search-result')] | //div[contains(@class,'suggestion')]//li")
                );

                System.out.println("  >> Found " + suggestions.size() + " suggestions");

                if (suggestions.size() > 0) {
                    // Click first suggestion
                    clickUsingJS(suggestions.get(0));
                    System.out.println("  >> Destination city selected from dropdown: " + city);
                } else {
                    // No suggestions, press Tab to move to next field
                    destinationInput.sendKeys(Keys.TAB);
                    System.out.println("  >> No suggestions, moved to next field");
                }
            } catch (Exception e) {
                System.out.println("  >> Suggestion selection failed: " + e.getMessage());
                destinationInput.sendKeys(Keys.TAB);
            }

            waitForPageLoad(1000);

        } catch (Exception e) {
            System.out.println("Error entering destination: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void selectDate() {
        try {
            System.out.println("Selecting travel date...");
            waitForPageLoad(1000);

            // Check current value
            String currentDate = dateInput.getAttribute("value");
            System.out.println("  >> Current date value: " + currentDate);

            // Click the date field to open calendar
            waitForElementToBeClickable(dateInput);
            clickUsingJS(dateInput);
            System.out.println("  >> Clicked date field");
            waitForPageLoad(2000);

            // Try to find and click an available date in the calendar
            try {
                // Look for available dates (not disabled, not past)
                List<WebElement> availableDates = driver.findElements(
                    By.xpath("//div[contains(@class,'DayPicker-Day') and not(contains(@class,'disabled')) and not(contains(@class,'outside'))]")
                );

                if (availableDates.size() > 0) {
                    System.out.println("  >> Found " + availableDates.size() + " available dates in calendar");

                    // Click tomorrow or next available date (index 1 or 2)
                    int dateIndex = Math.min(1, availableDates.size() - 1);
                    clickUsingJS(availableDates.get(dateIndex));
                    System.out.println("  >> Date selected from calendar");
                } else {
                    System.out.println("  >> No available dates found in calendar, using default date");
                    // Close calendar by clicking somewhere else
                    clickUsingJS(sourceInput);
                }
            } catch (Exception e) {
                System.out.println("  >> Calendar not found or error: " + e.getMessage());
                System.out.println("  >> Using default date: " + currentDate);
                // Close any open calendar
                try {
                    clickUsingJS(sourceInput);
                } catch (Exception ex) {
                    // Ignore
                }
            }

            waitForPageLoad(1000);

        } catch (Exception e) {
            System.out.println("Error selecting date: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public AbhiBusResultsPage clickSearch() {
        try {
            System.out.println("Clicking search button...");
            waitForPageLoad(1000);

            // Try multiple search button selectors
            List<String> searchButtonSelectors = List.of(
                "//a[contains(@class,'btn-search')]",
                "//a[contains(.,'Search') and @role='button']",
                "//button[contains(.,'Search')]",
                "//a[@role='button'][.//span[contains(text(),'Search')]]"
            );

            boolean clicked = false;
            for (String selector : searchButtonSelectors) {
                try {
                    List<WebElement> buttons = driver.findElements(By.xpath(selector));
                    if (!buttons.isEmpty()) {
                        System.out.println("  >> Found search button using: " + selector);
                        scrollToElement(buttons.get(0));
                        waitForElementToBeClickable(buttons.get(0));
                        clickUsingJS(buttons.get(0));
                        clicked = true;
                        System.out.println("  >> Search button clicked");
                        break;
                    }
                } catch (Exception e) {
                    continue;
                }
            }

            if (!clicked) {
                System.out.println("  >> Could not find search button, trying generic selector");
                scrollToElement(searchButton);
                clickUsingJS(searchButton);
            }

            waitForPageLoad(3000);

        } catch (Exception e) {
            System.out.println("Error clicking search: " + e.getMessage());
            e.printStackTrace();
        }
        return new AbhiBusResultsPage(driver);
    }

    public boolean isHomePageLoaded() {
        try {
            waitForPageLoad(2000);
            return isElementDisplayed(sourceInput);
        } catch (Exception e) {
            return false;
        }
    }
}

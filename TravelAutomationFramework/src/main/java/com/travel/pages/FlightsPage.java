package com.travel.pages;

import com.travel.base.BasePage;
import com.travel.utils.DateUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FlightsPage extends BasePage {

    @FindBy(id = "fromCity")
    private WebElement fromCityField;

    @FindBy(id = "toCity")
    private WebElement toCityField;

    @FindBy(xpath = "//label[@for='departure']")
    private WebElement departureDate;

    @FindBy(xpath = "//a[contains(@class,'primaryBtn') or contains(@class,'widgetSearchBtn')]")
    private WebElement searchButton;

    public FlightsPage(WebDriver driver) {
        super(driver);
    }

    public void enterSourceCity(String city) {
        try {
            waitForPageLoad(1000);

            // Close any popups first
            closeAllPopups();
            waitForPageLoad(500);

            System.out.println("Clicking on fromCity field (data-cy='fromCity') to open dropdown...");
            waitForElementToBeClickable(fromCityField);

            // First try regular click
            try {
                fromCityField.click();
                System.out.println("  >> Regular click performed");
            } catch (Exception e) {
                System.out.println("  >> Regular click failed, trying JS click");
                clickUsingJS(fromCityField);
            }

            // Wait for dropdown to appear
            System.out.println("Waiting for dropdown to appear...");
            waitForPageLoad(3000);

            // Find the input field with placeholder="From"
            WebElement inputField = findInputFieldByPlaceholder("From");
            if (inputField != null) {
                System.out.println("Found source input field, entering city: " + city);

                // Enter text using JavaScript
                clearAndEnterText(inputField, city);
                waitForPageLoad(1500);

                // Wait for suggestions and click first one
                clickFirstSuggestion(city);
            } else {
                System.out.println("ERROR: Could not find source city input field with placeholder='From'");
                System.out.println("The dropdown may not have opened. Check if there are overlays or the field is not clickable.");
            }
        } catch (Exception e) {
            System.out.println("Error entering source city: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void enterDestinationCity(String city) {
        try {
            waitForPageLoad(1000);

            System.out.println("Clicking on toCity field (data-cy='toCity') to open dropdown...");
            waitForElementToBeClickable(toCityField);

            // First try regular click
            try {
                toCityField.click();
                System.out.println("  >> Regular click performed");
            } catch (Exception e) {
                System.out.println("  >> Regular click failed, trying JS click");
                clickUsingJS(toCityField);
            }

            // Wait for dropdown to appear
            System.out.println("Waiting for dropdown to appear...");
            waitForPageLoad(3000);

            // Find the input field with placeholder="To"
            WebElement inputField = findInputFieldByPlaceholder("To");
            if (inputField != null) {
                System.out.println("Found destination input field, entering city: " + city);

                // Enter text using JavaScript
                clearAndEnterText(inputField, city);
                waitForPageLoad(1500);

                // Wait for suggestions and click first one
                clickFirstSuggestion(city);
            } else {
                System.out.println("ERROR: Could not find destination city input field with placeholder='To'");
                System.out.println("The dropdown may not have opened. Check if there are overlays or the field is not clickable.");
            }
        } catch (Exception e) {
            System.out.println("Error entering destination city: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearAndEnterText(WebElement element, String text) {
        try {
            // Use JavaScript to set value and trigger input event
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;

            // Clear the field first
            js.executeScript("arguments[0].value = '';", element);
            waitForPageLoad(300);

            // Set the new value
            js.executeScript("arguments[0].value = arguments[1];", element, text);
            waitForPageLoad(300);

            // Trigger input event to activate autocomplete
            js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", element);
            js.executeScript("arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", element);

            System.out.println("  >> Text entered using JavaScript: " + text);
        } catch (Exception e) {
            System.out.println("  >> Error in clearAndEnterText: " + e.getMessage());
        }
    }

    private WebElement findInputFieldByPlaceholder(String placeholder) {
        System.out.println(">>> SEARCHING FOR INPUT FIELD WITH PLACEHOLDER: " + placeholder + " <<<");

        // Wait explicitly for the dropdown input to appear
        try {
            System.out.println("Waiting for input with placeholder to appear...");
            By locator = By.xpath("//input[@placeholder='" + placeholder + "']");
            waitForElementToBePresent(locator);
            waitForPageLoad(500);

            WebElement input = driver.findElement(locator);
            if (input.isDisplayed() && input.isEnabled()) {
                System.out.println("  >> Found input with placeholder: " + placeholder);
                System.out.println("  >> USING THIS INPUT!");
                return input;
            }
        } catch (Exception e) {
            System.out.println("Could not find input with explicit wait: " + e.getMessage());
        }

        // Fallback: scan all inputs for debugging
        waitForPageLoad(2000);

        try {
            // First, let's see ALL inputs on the page for debugging
            List<WebElement> allInputs = driver.findElements(By.xpath("//input"));
            System.out.println("DEBUG: Found " + allInputs.size() + " total input fields on page");

            for (int i = 0; i < Math.min(10, allInputs.size()); i++) {
                try {
                    WebElement inp = allInputs.get(i);
                    String ph = inp.getAttribute("placeholder");
                    String cls = inp.getAttribute("class");
                    String val = inp.getAttribute("value");
                    boolean visible = inp.isDisplayed();
                    System.out.println("  Input " + i + ": placeholder='" + ph + "', class='" + cls + "', value='" + val + "', visible=" + visible);

                    // If this matches our placeholder, use it
                    if (placeholder.equals(ph) && visible) {
                        System.out.println("  >> FOUND MATCHING INPUT!");
                        return inp;
                    }
                } catch (Exception e) {
                    System.out.println("  Input " + i + ": Error reading - " + e.getMessage());
                }
            }

            System.out.println("ERROR: No visible input field found with placeholder='" + placeholder + "'!");
        } catch (Exception e) {
            System.out.println("ERROR finding inputs: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    private void clickFirstSuggestion(String city) {
        System.out.println("Looking for suggestion dropdown for city: " + city);
        waitForPageLoad(2000);  // Wait for dropdown to appear

        List<String> suggestionLocators = new ArrayList<>();
        suggestionLocators.add("//ul[@role='listbox']//li//p[contains(text(),'" + city + "')]");
        suggestionLocators.add("//div[@class='react-autosuggest__suggestions-container--open']//p[contains(text(),'" + city + "')]");
        suggestionLocators.add("//li[contains(@class,'suggestion')]//p[contains(text(),'" + city + "')]");
        suggestionLocators.add("//div[contains(@class,'autosuggest')]//p[contains(text(),'" + city + "')]");
        suggestionLocators.add("//p[contains(text(),'" + city + "')]");

        for (String locator : suggestionLocators) {
            try {
                By suggestionBy = By.xpath(locator);
                List<WebElement> suggestions = driver.findElements(suggestionBy);
                System.out.println("  Locator '" + locator + "' found " + suggestions.size() + " suggestions");

                if (!suggestions.isEmpty()) {
                    for (WebElement sugg : suggestions) {
                        try {
                            if (sugg.isDisplayed()) {
                                System.out.println("  >> Found visible suggestion: " + sugg.getText());
                                System.out.println("  >> Clicking suggestion...");
                                clickUsingJS(sugg);
                                waitForPageLoad(1000);
                                System.out.println("  >> Suggestion clicked successfully");
                                return;
                            }
                        } catch (Exception e) {
                            continue;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("  Error with locator: " + e.getMessage());
                continue;
            }
        }
        System.out.println("Could not find suggestion for city: " + city);
    }

    public void selectNextMonthDate() {
        try {
            waitForPageLoad();
            waitForElementToBeClickable(departureDate);
            clickUsingJS(departureDate);
            waitForPageLoad(2000);

            System.out.println("Date picker opened. Calendar shows 2 months at once");

            // EXTRACT PRICES FROM CALENDAR!
            extractAndPrintCalendarPrices();

            // Now select the cheapest date
            selectCheapestDateFromCalendar();

            waitForPageLoad();
        } catch (Exception e) {
            System.out.println("Error selecting date: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void extractAndPrintCalendarPrices() {
        try {
            System.out.println("\n========================================");
            System.out.println("EXTRACTING FLIGHT PRICES FROM CALENDAR");
            System.out.println("========================================");

            // Get all date cells with prices from the calendar
            List<WebElement> dateCells = driver.findElements(
                By.xpath("//div[@class='DayPicker-Day']//div[@class='dateInnerCell']")
            );

            System.out.println("Found " + dateCells.size() + " dates with prices in calendar");

            List<DatePrice> datePrices = new ArrayList<>();

            for (WebElement dateCell : dateCells) {
                try {
                    // Get the day number
                    String dayText = dateCell.findElement(By.xpath(".//p[1]")).getText();

                    // Get the price (second <p> tag with class 'todayPrice')
                    List<WebElement> priceElements = dateCell.findElements(By.xpath(".//p[contains(@class,'todayPrice')]"));

                    if (!priceElements.isEmpty() && !dayText.isEmpty()) {
                        String priceText = priceElements.get(0).getText().trim();

                        // Only process if price is not empty
                        if (!priceText.isEmpty() && !priceText.equals("-")) {
                            // Remove commas and convert to integer
                            String cleanPrice = priceText.replace(",", "").replaceAll("[^0-9]", "");

                            if (!cleanPrice.isEmpty()) {
                                int price = Integer.parseInt(cleanPrice);
                                datePrices.add(new DatePrice(dayText, price));
                            }
                        }
                    }
                } catch (Exception e) {
                    // Skip dates without valid prices
                    continue;
                }
            }

            // Sort by price
            Collections.sort(datePrices, (a, b) -> Integer.compare(a.price, b.price));

            if (datePrices.size() >= 2) {
                System.out.println("\nCHEAPEST DATES TO FLY:");
                System.out.println("===========================================");
                System.out.println("1. CHEAPEST:        Date " + datePrices.get(0).day + " - ₹" + datePrices.get(0).price);
                System.out.println("2. SECOND CHEAPEST: Date " + datePrices.get(1).day + " - ₹" + datePrices.get(1).price);
                System.out.println("===========================================");

                // Print all prices for reference
                System.out.println("\nAll available dates and prices:");
                for (int i = 0; i < Math.min(10, datePrices.size()); i++) {
                    DatePrice dp = datePrices.get(i);
                    System.out.println("  Date " + dp.day + ": ₹" + dp.price);
                }
                System.out.println("========================================\n");
            } else {
                System.out.println("Not enough price data found in calendar");
            }

        } catch (Exception e) {
            System.out.println("Error extracting calendar prices: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void selectCheapestDateFromCalendar() {
        try {
            System.out.println("Selecting the cheapest date from calendar...");

            // Get all date cells with prices
            List<WebElement> dateCells = driver.findElements(
                By.xpath("//div[@class='DayPicker-Day']//div[@class='dateInnerCell']")
            );

            WebElement cheapestDateElement = null;
            int cheapestPrice = Integer.MAX_VALUE;

            for (WebElement dateCell : dateCells) {
                try {
                    List<WebElement> priceElements = dateCell.findElements(By.xpath(".//p[contains(@class,'todayPrice')]"));

                    if (!priceElements.isEmpty()) {
                        String priceText = priceElements.get(0).getText().trim();

                        if (!priceText.isEmpty() && !priceText.equals("-")) {
                            String cleanPrice = priceText.replace(",", "").replaceAll("[^0-9]", "");

                            if (!cleanPrice.isEmpty()) {
                                int price = Integer.parseInt(cleanPrice);

                                if (price < cheapestPrice) {
                                    cheapestPrice = price;
                                    cheapestDateElement = dateCell.findElement(By.xpath("./.."));
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    continue;
                }
            }

            if (cheapestDateElement != null) {
                System.out.println("  >> Clicking cheapest date (₹" + cheapestPrice + ")");
                clickUsingJS(cheapestDateElement);
                System.out.println("  >> Cheapest date selected successfully!");
            } else {
                // Fallback: select day 15
                System.out.println("Could not find cheapest date, selecting day 15 as fallback");
                By dateLocator = By.xpath("//div[@class='DayPicker-Month'][2]//p[text()='15']");
                List<WebElement> dates = driver.findElements(dateLocator);
                if (!dates.isEmpty()) {
                    clickUsingJS(dates.get(0));
                }
            }

        } catch (Exception e) {
            System.out.println("Error selecting cheapest date: " + e.getMessage());
        }
    }

    // Inner class to hold date and price data
    private class DatePrice {
        String day;
        int price;

        DatePrice(String day, int price) {
            this.day = day;
            this.price = price;
        }
    }

    public FlightResultsPage clickSearchButton() {
        try {
            System.out.println("Preparing to click Search button...");
            waitForPageLoad(2000);

            // Verify all fields are filled before clicking search
            System.out.println("Verifying form fields before search...");
            try {
                String fromValue = fromCityField.getAttribute("value");
                String toValue = toCityField.getAttribute("value");
                System.out.println("  From: " + fromValue);
                System.out.println("  To: " + toValue);

                if (fromValue == null || fromValue.isEmpty()) {
                    System.out.println("  WARNING: Source city is empty!");
                }
                if (toValue == null || toValue.isEmpty()) {
                    System.out.println("  WARNING: Destination city is empty!");
                }
            } catch (Exception e) {
                System.out.println("  Could not verify field values: " + e.getMessage());
            }

            // Get current URL before clicking
            String currentUrl = driver.getCurrentUrl();
            System.out.println("Current URL before search: " + currentUrl);

            // Wait for the search button to be present
            System.out.println("Looking for search button with class 'widgetSearchBtn'...");
            waitForElementToBeClickable(searchButton);

            // Scroll to make it visible
            scrollToElement(searchButton);
            waitForPageLoad(500);

            System.out.println("Search button found, clicking...");

            // Try regular click first
            try {
                searchButton.click();
                System.out.println("  >> Search button clicked (regular click)");
            } catch (Exception e) {
                System.out.println("  >> Regular click failed, trying JS click");
                clickUsingJS(searchButton);
                System.out.println("  >> Search button clicked (JS click)");
            }

            // Wait for URL to change or page to load
            System.out.println("Waiting for page to redirect...");
            waitForPageLoad(5000);

            String newUrl = driver.getCurrentUrl();
            System.out.println("URL after search: " + newUrl);

            if (currentUrl.equals(newUrl)) {
                System.out.println("WARNING: URL did not change! Still on same page.");
                System.out.println("This may indicate MakeMyTrip bot detection is blocking the search.");
            } else {
                System.out.println("URL changed successfully - navigated to results page");
            }

            // Check page title
            String pageTitle = driver.getTitle();
            System.out.println("Page title: " + pageTitle);

        } catch (Exception e) {
            System.out.println("Error clicking search button: " + e.getMessage());
            e.printStackTrace();
        }
        return new FlightResultsPage(driver);
    }

    public boolean isFlightsPageLoaded() {
        return isElementDisplayed(fromCityField);
    }
}

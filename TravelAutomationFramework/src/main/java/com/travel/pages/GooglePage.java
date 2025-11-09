package com.travel.pages;

import com.travel.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.ArrayList;
import java.util.List;

public class GooglePage extends BasePage {

    @FindBy(name = "q")
    private WebElement searchBox;

    @FindBy(xpath = "//textarea[@name='q']")
    private WebElement searchTextArea;

    public GooglePage(WebDriver driver) {
        super(driver);
    }

    public void searchFor(String query) {
        try {
            waitForPageLoad(3000);

            // Try multiple search box locators
            List<String> searchLocators = new ArrayList<>();
            searchLocators.add("//textarea[@name='q']");
            searchLocators.add("//input[@name='q']");
            searchLocators.add("//textarea[@title='Search']");
            searchLocators.add("//input[@title='Search']");
            searchLocators.add("//textarea[@role='combobox']");

            WebElement searchElement = null;

            for (String locator : searchLocators) {
                try {
                    List<WebElement> elements = driver.findElements(By.xpath(locator));
                    if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                        searchElement = elements.get(0);
                        System.out.println("Found search box using: " + locator);
                        break;
                    }
                } catch (Exception e) {
                    continue;
                }
            }

            if (searchElement != null) {
                waitForElementToBeVisible(searchElement);
                searchElement.clear();
                searchElement.sendKeys(query);
                searchElement.submit();
                waitForPageLoad();
                System.out.println("Search performed successfully for: " + query);
            } else {
                System.out.println("Search box not found on Google page - trying alternative method");
                // Try URL-based search as fallback
                driver.get("https://www.google.com/search?q=" + query.replace(" ", "+"));
                waitForPageLoad();
            }
        } catch (Exception e) {
            System.out.println("Error performing search: " + e.getMessage());
        }
    }

    public boolean isGooglePageLoaded() {
        try {
            waitForPageLoad(2000);

            // Check multiple ways to verify Google page
            String currentUrl = driver.getCurrentUrl();
            String pageTitle = driver.getTitle();

            boolean urlCheck = currentUrl.contains("google.com");
            boolean titleCheck = pageTitle.toLowerCase().contains("google");
            boolean searchBoxCheck = isElementDisplayed(searchBox) || isElementDisplayed(searchTextArea);

            System.out.println("Google Page Verification:");
            System.out.println("  URL contains 'google.com': " + urlCheck);
            System.out.println("  Title contains 'google': " + titleCheck);
            System.out.println("  Search box present: " + searchBoxCheck);
            System.out.println("  Current URL: " + currentUrl);
            System.out.println("  Page Title: " + pageTitle);

            return urlCheck || titleCheck || searchBoxCheck;
        } catch (Exception e) {
            System.out.println("Error checking if Google page loaded: " + e.getMessage());
            return false;
        }
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}

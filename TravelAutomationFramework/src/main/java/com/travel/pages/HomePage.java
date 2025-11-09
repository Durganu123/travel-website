package com.travel.pages;

import com.travel.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class HomePage extends BasePage {

    @FindBy(xpath = "//span[text()='Flights']|//a[@href='https://www.makemytrip.com/flights/']")
    private WebElement flightsTab;

    @FindBy(xpath = "//li[@data-cy='menu_Hotels']")
    private WebElement hotelsTab;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void closePopupsIfPresent() {
        try {
            waitForPageLoad(3000);

            // Try multiple popup close strategies
            closeAllPopups();

            // Additional specific popup handling
            try {
                List<WebElement> modals = driver.findElements(
                    By.xpath("//div[contains(@class,'modal')]//span[contains(@class,'close')]")
                );
                for (WebElement modal : modals) {
                    if (modal.isDisplayed()) {
                        clickUsingJS(modal);
                        waitForPageLoad(500);
                    }
                }
            } catch (Exception e) {
                // Ignore
            }

            waitForPageLoad(1000);
        } catch (Exception e) {
            // Popup not present, continue
            System.out.println("No popups to close or error: " + e.getMessage());
        }
    }

    public FlightsPage clickOnFlights() {
        closePopupsIfPresent();
        waitForPageLoad();
        waitForElementToBeClickable(flightsTab);
        clickUsingJS(flightsTab);
        waitForPageLoad();
        return new FlightsPage(driver);
    }

    public boolean isHomePageLoaded() {
        try {
            waitForPageLoad(2000);
            return isElementDisplayed(flightsTab);
        } catch (Exception e) {
            return false;
        }
    }
}

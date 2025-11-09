package com.travel.pages;

import com.travel.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlightResultsPage extends BasePage {

    public FlightResultsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForFlightResults() {
        try {
            System.out.println("Waiting for flight results to load...");
            Thread.sleep(8000); // Increased wait time

            // Check for MakeMyTrip bot detection
            checkForBotDetection();

            // Scroll down to load more results
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("window.scrollBy(0, 500)");
            Thread.sleep(2000);

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void checkForBotDetection() {
        try {
            String pageSource = driver.getPageSource();
            String currentUrl = driver.getCurrentUrl();
            String pageTitle = driver.getTitle();

            System.out.println("\n========================================");
            System.out.println("BOT DETECTION CHECK");
            System.out.println("========================================");

            // Check for "200k" or other bot detection indicators
            if (pageSource.contains("200k") || pageSource.contains("200000")) {
                System.out.println("⚠️  BOT DETECTION TRIGGERED!");
                System.out.println("MakeMyTrip detected automation and blocked the results page.");
                System.out.println("This is indicated by '200k' appearing on the page.");
                System.out.println("\nThis is NOT a framework issue - MakeMyTrip intentionally blocks automation.");
                System.out.println("See IMPORTANT_README.md for details.");
            } else if (pageTitle == null || pageTitle.isEmpty() || pageTitle.equals("")) {
                System.out.println("⚠️  Page title is empty - possible bot detection");
            } else {
                System.out.println("✓ No obvious bot detection indicators found");
                System.out.println("Page Title: " + pageTitle);
            }

            System.out.println("Current URL: " + currentUrl);
            System.out.println("========================================\n");

        } catch (Exception e) {
            System.out.println("Could not check for bot detection: " + e.getMessage());
        }
    }

    public List<Map<String, String>> getAllFlightDetails() {
        List<Map<String, String>> flightDetailsList = new ArrayList<>();

        try {
            // Try multiple locators to find flight cards
            List<WebElement> flightCards = new ArrayList<>();

            // Strategy 1: Common flight card locators
            List<String> cardLocators = new ArrayList<>();
            cardLocators.add("//div[contains(@class,'listingCard')]");
            cardLocators.add("//div[contains(@class,'fli-list')]");
            cardLocators.add("//div[contains(@class,'flight')]//div[contains(@class,'card')]");
            cardLocators.add("//div[@class='makeFlex column']");

            for (String locator : cardLocators) {
                flightCards = driver.findElements(By.xpath(locator));
                if (flightCards.size() > 0) {
                    System.out.println("Found " + flightCards.size() + " flight cards using locator: " + locator);
                    break;
                }
            }

            if (flightCards.isEmpty()) {
                System.out.println("No flight cards found. Trying alternative approach...");
                return flightDetailsList;
            }

            // Extract details from each flight card
            int count = 0;
            for (WebElement flightCard : flightCards) {
                try {
                    Map<String, String> flightDetails = extractFlightDetails(flightCard, count);
                    if (flightDetails != null && !flightDetails.isEmpty()) {
                        flightDetailsList.add(flightDetails);
                        count++;

                        // Limit to 10 flights for performance
                        if (count >= 10) break;
                    }
                } catch (Exception e) {
                    System.out.println("Could not extract details for flight card " + count + ": " + e.getMessage());
                    continue;
                }
            }

            System.out.println("Total flights extracted: " + flightDetailsList.size());

        } catch (Exception e) {
            System.out.println("Error in getAllFlightDetails: " + e.getMessage());
            e.printStackTrace();
        }

        return flightDetailsList;
    }

    private Map<String, String> extractFlightDetails(WebElement flightCard, int index) {
        Map<String, String> flightDetails = new HashMap<>();

        try {
            // Extract Airline Name
            String airlineName = extractAirlineName(flightCard, index);

            // Extract Price
            String price = extractPrice(flightCard, index);

            // Extract Times
            String departureTime = extractDepartureTime(flightCard);
            String arrivalTime = extractArrivalTime(flightCard);

            // Extract Duration
            String duration = extractDuration(flightCard);

            // Only add if we have at least price
            if (price != null && !price.isEmpty()) {
                flightDetails.put("airline", airlineName != null ? airlineName : "Unknown Airline");
                flightDetails.put("price", price);
                flightDetails.put("departureTime", departureTime != null ? departureTime : "N/A");
                flightDetails.put("arrivalTime", arrivalTime != null ? arrivalTime : "N/A");
                flightDetails.put("duration", duration != null ? duration : "N/A");

                return flightDetails;
            }

        } catch (Exception e) {
            System.out.println("Error extracting flight " + index + ": " + e.getMessage());
        }

        return null;
    }

    private String extractAirlineName(WebElement flightCard, int index) {
        List<String> airlineLocators = new ArrayList<>();
        airlineLocators.add(".//p[contains(@class,'boldFont')]");
        airlineLocators.add(".//span[contains(@class,'boldFont')]");
        airlineLocators.add(".//div[contains(@class,'airline')]//p");
        airlineLocators.add(".//img[@alt]");

        for (String locator : airlineLocators) {
            try {
                List<WebElement> elements = flightCard.findElements(By.xpath(locator));
                if (!elements.isEmpty()) {
                    String text = locator.contains("img") ?
                        elements.get(0).getAttribute("alt") :
                        elements.get(0).getText();
                    if (text != null && !text.trim().isEmpty()) {
                        return text.trim();
                    }
                }
            } catch (Exception e) {
                continue;
            }
        }
        return "Flight " + (index + 1);
    }

    private String extractPrice(WebElement flightCard, int index) {
        List<String> priceLocators = new ArrayList<>();
        priceLocators.add(".//p[contains(text(),'₹')]");
        priceLocators.add(".//div[contains(@class,'price')]//p");
        priceLocators.add(".//span[contains(text(),'₹')]");
        priceLocators.add(".//p[contains(@class,'price')]");

        for (String locator : priceLocators) {
            try {
                List<WebElement> elements = flightCard.findElements(By.xpath(locator));
                for (WebElement element : elements) {
                    String text = element.getText();
                    if (text != null && text.contains("₹")) {
                        // Extract numeric price
                        String cleanPrice = text.replace("₹", "")
                                               .replace(",", "")
                                               .replaceAll("[^0-9]", "")
                                               .trim();
                        if (!cleanPrice.isEmpty()) {
                            return cleanPrice;
                        }
                    }
                }
            } catch (Exception e) {
                continue;
            }
        }
        return null;
    }

    private String extractDepartureTime(WebElement flightCard) {
        List<String> timeLocators = new ArrayList<>();
        timeLocators.add(".//div[contains(@class,'timeCont')]//p[1]");
        timeLocators.add(".//p[contains(@class,'time')][1]");
        timeLocators.add("(.//p[contains(text(),':')])[1]");

        return extractTextByLocators(flightCard, timeLocators);
    }

    private String extractArrivalTime(WebElement flightCard) {
        List<String> timeLocators = new ArrayList<>();
        timeLocators.add(".//div[contains(@class,'timeCont')]//p[last()]");
        timeLocators.add(".//p[contains(@class,'time')][2]");
        timeLocators.add("(.//p[contains(text(),':')])[2]");

        return extractTextByLocators(flightCard, timeLocators);
    }

    private String extractDuration(WebElement flightCard) {
        List<String> durationLocators = new ArrayList<>();
        durationLocators.add(".//p[contains(text(),'h') and contains(text(),'m')]");
        durationLocators.add(".//p[contains(text(),'h')]");
        durationLocators.add(".//div[contains(@class,'duration')]//p");

        return extractTextByLocators(flightCard, durationLocators);
    }

    private String extractTextByLocators(WebElement parent, List<String> locators) {
        for (String locator : locators) {
            try {
                List<WebElement> elements = parent.findElements(By.xpath(locator));
                if (!elements.isEmpty()) {
                    String text = elements.get(0).getText();
                    if (text != null && !text.trim().isEmpty()) {
                        return text.trim();
                    }
                }
            } catch (Exception e) {
                continue;
            }
        }
        return null;
    }

    public List<Map<String, String>> getSortedFlightsByPrice() {
        List<Map<String, String>> flights = getAllFlightDetails();

        // Sort flights by price
        Collections.sort(flights, (f1, f2) -> {
            try {
                int price1 = Integer.parseInt(f1.get("price"));
                int price2 = Integer.parseInt(f2.get("price"));
                return Integer.compare(price1, price2);
            } catch (NumberFormatException e) {
                return 0;
            }
        });

        return flights;
    }

    public Map<String, String> getCheapestFlight() {
        List<Map<String, String>> sortedFlights = getSortedFlightsByPrice();
        if (!sortedFlights.isEmpty()) {
            return sortedFlights.get(0);
        }
        return null;
    }

    public Map<String, String> getSecondCheapestFlight() {
        List<Map<String, String>> sortedFlights = getSortedFlightsByPrice();
        if (sortedFlights.size() >= 2) {
            return sortedFlights.get(1);
        }
        return null;
    }

    public void printFlightDetails(String label, Map<String, String> flight) {
        if (flight != null) {
            System.out.println("\n" + label + ":");
            System.out.println("===========================================");
            System.out.println("Airline: " + flight.get("airline"));
            System.out.println("Price: ₹" + flight.get("price"));
            System.out.println("Departure Time: " + flight.get("departureTime"));
            System.out.println("Arrival Time: " + flight.get("arrivalTime"));
            System.out.println("Duration: " + flight.get("duration"));
            System.out.println("===========================================");
        } else {
            System.out.println(label + " not found!");
        }
    }

    public boolean areFlightResultsDisplayed() {
        try {
            List<WebElement> cards = driver.findElements(By.xpath("//div[contains(@class,'listingCard')]|//div[contains(@class,'fli-list')]"));
            boolean hasResults = cards != null && cards.size() > 0;
            System.out.println("Flight results displayed: " + hasResults + " (Found " + (cards != null ? cards.size() : 0) + " cards)");
            return hasResults;
        } catch (Exception e) {
            System.out.println("Error checking flight results: " + e.getMessage());
            return false;
        }
    }
}

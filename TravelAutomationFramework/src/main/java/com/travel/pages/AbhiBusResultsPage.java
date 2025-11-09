package com.travel.pages;

import com.travel.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.*;

public class AbhiBusResultsPage extends BasePage {

    public AbhiBusResultsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForResults() {
        try {
            System.out.println("Waiting for bus results to load...");
            Thread.sleep(5000);

            // Scroll to load more results
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
            js.executeScript("window.scrollBy(0, 500)");
            Thread.sleep(2000);

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public List<Map<String, String>> getAllBusDetails() {
        List<Map<String, String>> busList = new ArrayList<>();

        try {
            // Try to find bus cards/listings
            List<WebElement> busCards = driver.findElements(
                By.xpath("//div[contains(@class,'bus-item') or contains(@class,'search-list')]")
            );

            System.out.println("Found " + busCards.size() + " bus listings");

            for (int i = 0; i < Math.min(10, busCards.size()); i++) {
                try {
                    WebElement busCard = busCards.get(i);
                    Map<String, String> busDetails = new HashMap<>();

                    // Extract bus name/operator
                    try {
                        WebElement nameElement = busCard.findElement(
                            By.xpath(".//div[contains(@class,'travels-name') or contains(@class,'operator')]")
                        );
                        busDetails.put("operator", nameElement.getText().trim());
                    } catch (Exception e) {
                        busDetails.put("operator", "Unknown");
                    }

                    // Extract price
                    try {
                        WebElement priceElement = busCard.findElement(
                            By.xpath(".//span[contains(@class,'fare') or contains(@class,'price')]")
                        );
                        String priceText = priceElement.getText().trim();
                        String cleanPrice = priceText.replaceAll("[^0-9]", "");
                        busDetails.put("price", cleanPrice);
                    } catch (Exception e) {
                        busDetails.put("price", "0");
                    }

                    // Extract departure time
                    try {
                        WebElement timeElement = busCard.findElement(
                            By.xpath(".//span[contains(@class,'dep-time') or contains(@class,'departure')]")
                        );
                        busDetails.put("departureTime", timeElement.getText().trim());
                    } catch (Exception e) {
                        busDetails.put("departureTime", "N/A");
                    }

                    // Extract duration
                    try {
                        WebElement durationElement = busCard.findElement(
                            By.xpath(".//span[contains(@class,'duration') or contains(@class,'travel-time')]")
                        );
                        busDetails.put("duration", durationElement.getText().trim());
                    } catch (Exception e) {
                        busDetails.put("duration", "N/A");
                    }

                    // Only add if price is valid
                    if (!busDetails.get("price").equals("0")) {
                        busList.add(busDetails);
                    }

                } catch (Exception e) {
                    System.out.println("Error extracting bus " + i + ": " + e.getMessage());
                    continue;
                }
            }

            System.out.println("Successfully extracted " + busList.size() + " buses");

        } catch (Exception e) {
            System.out.println("Error getting bus details: " + e.getMessage());
        }

        return busList;
    }

    public List<Map<String, String>> getSortedBusesByPrice() {
        List<Map<String, String>> buses = getAllBusDetails();

        // Sort by price
        Collections.sort(buses, (b1, b2) -> {
            try {
                int price1 = Integer.parseInt(b1.get("price"));
                int price2 = Integer.parseInt(b2.get("price"));
                return Integer.compare(price1, price2);
            } catch (NumberFormatException e) {
                return 0;
            }
        });

        return buses;
    }

    public Map<String, String> getCheapestBus() {
        List<Map<String, String>> sortedBuses = getSortedBusesByPrice();
        if (!sortedBuses.isEmpty()) {
            return sortedBuses.get(0);
        }
        return null;
    }

    public Map<String, String> getSecondCheapestBus() {
        List<Map<String, String>> sortedBuses = getSortedBusesByPrice();
        if (sortedBuses.size() >= 2) {
            return sortedBuses.get(1);
        }
        return null;
    }

    public void printBusDetails(String label, Map<String, String> bus) {
        if (bus != null) {
            System.out.println("\n" + label + ":");
            System.out.println("===========================================");
            System.out.println("Operator: " + bus.get("operator"));
            System.out.println("Price: ₹" + bus.get("price"));
            System.out.println("Departure Time: " + bus.get("departureTime"));
            System.out.println("Duration: " + bus.get("duration"));
            System.out.println("===========================================");
        } else {
            System.out.println(label + " not found!");
        }
    }

    public boolean areResultsDisplayed() {
        try {
            List<WebElement> busCards = driver.findElements(
                By.xpath("//div[contains(@class,'bus-item') or contains(@class,'search-list')]")
            );
            boolean hasResults = busCards != null && busCards.size() > 0;
            System.out.println("Bus results displayed: " + hasResults + " (Found " + busCards.size() + " buses)");
            return hasResults;
        } catch (Exception e) {
            System.out.println("Error checking results: " + e.getMessage());
            return false;
        }
    }
}

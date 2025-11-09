# Travel Automation Framework

A comprehensive Selenium-based automation framework following the Page Object Model (POM) design pattern for testing travel booking websites.

## Project Structure

```
TravelAutomationFramework/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── travel/
│   │               ├── base/
│   │               │   ├── BasePage.java
│   │               │   └── BaseTest.java
│   │               ├── pages/
│   │               │   ├── HomePage.java
│   │               │   ├── FlightsPage.java
│   │               │   ├── FlightResultsPage.java
│   │               │   └── GooglePage.java
│   │               └── utils/
│   │                   ├── ConfigReader.java
│   │                   └── DateUtils.java
│   └── test/
│       ├── java/
│       │   └── com/
│       │       └── travel/
│       │           └── tests/
│       │               └── FlightBookingTest.java
│       └── resources/
│           ├── config.properties
│           └── testng.xml
├── pom.xml
└── README.md
```

## Technologies Used

- Java 11
- Maven
- Selenium WebDriver 4.15.0
- TestNG 7.8.0
- WebDriverManager 5.6.2

## Features

### Implemented Test Scenarios

1. **Flight Search and Price Comparison**
   - Navigate to MakeMyTrip
   - Go to Flights section
   - Enter source and destination cities
   - Select a date from next month
   - Search for flights
   - Identify and print cheapest and second cheapest flight details

2. **Multi-Tab Browser Navigation**
   - Open Google in a new browser tab
   - Switch to the new tab
   - Perform a search query
   - Verify search results

3. **Flight Filters and Sorting (Additional Scenario)**
   - Search for flights on a different route
   - Display top 3 cheapest flights
   - Compare multiple flight options

## Setup Instructions

### Prerequisites

- Java JDK 11 or higher
- Maven 3.6 or higher
- Chrome browser installed

### Installation

1. Clone or download the project to your local machine

2. Navigate to the project directory:
   ```bash
   cd TravelAutomationFramework
   ```

3. Install dependencies:
   ```bash
   mvn clean install
   ```

## Running Tests

### Method 1: Using Maven

Run all tests:
```bash
mvn test
```

Run specific test:
```bash
mvn test -Dtest=FlightBookingTest#testFlightSearch
```

### Method 2: Using TestNG XML

```bash
mvn test -DsuiteXmlFile=src/test/resources/testng.xml
```

### Method 3: Using IDE

1. Right-click on `testng.xml` file
2. Select "Run As" > "TestNG Suite"

## Configuration

Edit `src/test/resources/config.properties` to customize:

```properties
base.url=https://www.makemytrip.com
browser=chrome
source=Delhi
destination=Mumbai
```

### Supported Browsers

- Chrome (default)
- Firefox
- Edge

To change browser, update the `browser` property in `config.properties`.

## Page Object Model Structure

### Base Classes

- **BasePage**: Contains common methods for all page objects (click, sendKeys, wait, etc.)
- **BaseTest**: Handles WebDriver initialization and teardown

### Page Objects

- **HomePage**: Handles home page interactions
- **FlightsPage**: Manages flight search form
- **FlightResultsPage**: Processes search results and price comparison
- **GooglePage**: Handles Google search functionality

### Utilities

- **ConfigReader**: Reads configuration from properties file
- **DateUtils**: Utility methods for date calculations

## Test Reports

After test execution, TestNG generates reports in:
- `test-output/index.html` - Detailed HTML report
- `test-output/emailable-report.html` - Email-friendly report

## Key Features

1. **Page Object Model**: Clean separation of test logic and page objects
2. **WebDriverManager**: Automatic driver management
3. **Explicit Waits**: Robust element waiting mechanism
4. **Configurable**: Easy configuration through properties file
5. **TestNG Integration**: Parallel execution support and detailed reporting
6. **Utility Classes**: Reusable helper methods
7. **Price Comparison**: Automatic sorting and identification of cheapest flights

## Notes

- The framework uses MakeMyTrip as the sample travel website
- XPath locators may need updates if the website structure changes
- Test execution time varies based on network speed and page load times
- Popup handling is implemented for common MakeMyTrip popups

## Troubleshooting

### Common Issues

1. **WebDriver not found**: WebDriverManager should handle this automatically
2. **Element not found**: Website structure might have changed, update XPaths
3. **Tests failing**: Check internet connection and website availability
4. **Popup blocking tests**: Handled in HomePage.closePopupsIfPresent()

## Future Enhancements

- Add screenshot capture on failure
- Implement extent reports
- Add data-driven testing using Excel/CSV
- Implement logging using Log4j
- Add CI/CD integration
- Cross-browser testing in parallel

## Author

Created as part of Selenium Automation Framework demonstration

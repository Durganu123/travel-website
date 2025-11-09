# How to Switch Between MakeMyTrip and AbhiBus

Your framework now supports **TWO travel booking sites**:
1. **MakeMyTrip** - Flights
2. **AbhiBus** - Buses

## Quick Start

### To test **MakeMyTrip** (Flights):
Edit `src/test/resources/config.properties`:
```properties
test.site=makemytrip
```

Run tests:
```bash
mvn clean test
```

### To test **AbhiBus** (Buses):
Edit `src/test/resources/config.properties`:
```properties
test.site=abhibus
```

Run tests:
```bash
mvn clean test
```

## What Runs for Each Site

### MakeMyTrip (test.site=makemytrip)
✅ Runs: `FlightBookingTest`
- Flight search with calendar price extraction
- Cheapest & second cheapest flight dates
- Google search in new tab
- Additional scenarios (if enabled)

⏭️ Skips: `AbhiBusTest`

### AbhiBus (test.site=abhibus)
✅ Runs: `AbhiBusTest`
- Bus search
- Cheapest & second cheapest buses
- Price comparison

⏭️ Skips: `FlightBookingTest`

## Configuration Details

### config.properties
```properties
# Application Configuration
# Options: makemytrip, abhibus
test.site=makemytrip          ← CHANGE THIS

# URLs (automatically selected)
makemytrip.url=https://www.makemytrip.com
abhibus.url=https://www.abhibus.com

# Test Data (works for both sites)
source=Hyderabad
destination=Chennai
```

## Test Structure

```
src/test/java/com/travel/tests/
├── FlightBookingTest.java    (MakeMyTrip)
└── AbhiBusTest.java           (AbhiBus)

src/main/java/com/travel/pages/
├── HomePage.java              (MakeMyTrip)
├── FlightsPage.java           (MakeMyTrip)
├── FlightResultsPage.java     (MakeMyTrip)
├── AbhiBusHomePage.java       (AbhiBus)
└── AbhiBusResultsPage.java    (AbhiBus)
```

## Features

### MakeMyTrip Features
- ✅ Calendar price extraction (bypasses bot detection!)
- ✅ Cheapest date selection
- ✅ Enhanced stealth mode
- ✅ Graceful bot detection handling

### AbhiBus Features
- ✅ Bus search
- ✅ Price extraction
- ✅ Cheapest bus finding
- ✅ Operator details

## Notes

- **MakeMyTrip** may show bot detection on results page, but calendar prices work!
- **AbhiBus** typically has less aggressive bot detection
- Both sites use the same `source` and `destination` from config
- Switch anytime by changing `test.site` property

## Example Run

### MakeMyTrip:
```
========================================
Test Site: MAKEMYTRIP
========================================
Loading website: https://www.makemytrip.com
...
CHEAPEST DATES TO FLY:
===========================================
1. CHEAPEST:        Date 12 - ₹3,899
2. SECOND CHEAPEST: Date 18 - ₹4,050
===========================================
```

### AbhiBus:
```
========================================
Test Site: ABHIBUS
========================================
Loading website: https://www.abhibus.com
...
CHEAPEST BUS:
===========================================
Operator: Orange Travels
Price: ₹450
Departure Time: 10:30 PM
Duration: 6h 30m
===========================================
```

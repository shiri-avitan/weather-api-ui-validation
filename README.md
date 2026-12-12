# Weather API vs UI Validation

[![Weather Tests](https://github.com/shiri-avitan/weather-api-ui-validation/actions/workflows/tests.yml/badge.svg)](https://github.com/shiri-avitan/weather-api-ui-validation/actions/workflows/tests.yml)

Java test automation that checks the **Israel Meteorological Service (IMS)** website against its own API:
for six cities, every forecast day shown on [ims.gov.il](https://ims.gov.il/en) must match the
minimum and maximum temperature returned by the IMS JSON API.

The tests run against the **live, real site** in **GitHub Actions** on every push and once a day,
with headless Chrome.

---

## What is tested

| Area | Test | What it checks |
|---|---|---|
| API | `locationsListContainsMainCities` | `/en/locations_info` returns 200, JSON, the expected city names, and coordinates inside Israel |
| API | `forecastCoversConsecutiveDays` × 6 cities | At least 5 forecast days, with no gaps between dates |
| API | `temperaturesAreValid` × 6 cities | Every day has min ≤ max and realistic values |
| API | `unknownLocationHasNoDailyForecast` | An unknown location id returns no city forecast (negative test) |
| UI | `defaultLocationIsJerusalem` | The home page opens with Jerusalem selected |
| API vs UI | `websiteForecastMatchesApi` × 6 cities | Picks each city in the page's location box and compares **every day's "min°-max°"** with the API |

Cities: Jerusalem, Tel Aviv - Yafo, Haifa, Ashdod, Beer Sheva, Eilat (one data-driven table in `Cities.java`).

## Tech stack

- **Java 17**, **Maven**
- **Selenium 4** (Selenium Manager downloads the driver; no WebDriverManager needed)
- **REST Assured 5** for the API calls
- **TestNG 7**: data providers, soft asserts, test dependencies, `testng.xml` suite
- **GitHub Actions**: daily schedule, results table in the run summary, TestNG report as an artifact

## Framework design

```
src/test/java/com/shiri/weather/
├── api/
│   ├── ImsApiClient.java     # REST Assured client for the IMS endpoints
│   └── DailyForecast.java    # Java record: date, min, max (+ the text the website shows)
├── pages/
│   └── ImsHomePage.java      # Page Object: location picker and "Coming Days Forecast" cards
├── utils/
│   ├── Config.java           # -DbaseUrl and -Dheadless settings
│   └── DriverFactory.java    # Chrome setup (headless in CI)
└── tests/
    ├── Cities.java           # Test data: IMS location id + name
    ├── ForecastApiTests.java # API-only tests
    └── ApiVsUiTests.java     # The website must match the API
```

Design choices:

- **Explicit waits only** (`WebDriverWait`), no `Thread.sleep` and no implicit waits.
- **Stable locators**: each forecast card carries its date in `data-day-index`, so the test compares by date, not by position.
- **Soft asserts** compare all seven days for a city, so one run reports every mismatching day, not only the first.
- After picking a city, the page object waits until the forecast cards **actually change** before reading them.

## Run it locally

Needs Java 17+, Maven and Chrome.

```bash
mvn test                      # headless
mvn test -Dheadless=false     # watch the browser
```

## Background

This started as an older exercise that compared the IMS API with the weather page on Ynet.
When I brought it back:

- the old IMS endpoint returned **404**, and Ynet's page structure had changed;
- even with the new endpoint, **Ynet showed different numbers than IMS** for the same city and day
  (for example, Tel Aviv 9°–19° on Ynet vs 10°–20° in the IMS API), so a Ynet comparison would fail even when nothing is broken.

So the test now compares the IMS website with the IMS API, two views of the **same** source, where a
mismatch is a real defect. The project was also upgraded from Selenium 3 / TestNG 6 / Java 8.

## Notes

- The tests use a public government website, so a run can fail if the site is down or changes its layout.
  That is a real signal too: the daily run shows when the site changes.
- The IMS API returns **200 with no city data** (rather than 404) for an unknown location id; the negative test documents this behavior.

## License

MIT

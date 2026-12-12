package com.shiri.weather.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Page object for the "Coming Days Forecast" section of https://ims.gov.il/en */
public class ImsHomePage {

    private static final By DAY_BOXES = By.cssSelector(".day_box[data-day-index]");
    private static final By TEMP_RANGE = By.cssSelector(".temp-span");
    /** The second location box on the page belongs to "Coming Days Forecast". */
    private static final By FORECAST_LOCATION_INPUT = By.id("ims-ac-2-input");
    private static final By FORECAST_LOCATION_OPTIONS = By.cssSelector("#ims-ac-2-list [role='option']");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public ImsHomePage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    public ImsHomePage open() {
        driver.get(baseUrl + "/en");
        waitForForecast();
        return this;
    }

    public String selectedLocation() {
        return driver.findElement(FORECAST_LOCATION_INPUT).getAttribute("value");
    }

    /** Types a location name in the forecast box and picks the option with exactly that name. */
    public ImsHomePage selectLocation(String locationName) {
        boolean alreadySelected = locationName.equalsIgnoreCase(selectedLocation());
        String before = rangesAsText();
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(FORECAST_LOCATION_INPUT));
        scrollIntoView(input);
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(locationName);

        wait.until(d -> !d.findElements(FORECAST_LOCATION_OPTIONS).isEmpty());
        WebElement option = driver.findElements(FORECAST_LOCATION_OPTIONS).stream()
                .filter(o -> o.getText().trim().equalsIgnoreCase(locationName))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No location option named '" + locationName + "'"));
        option.click();

        wait.until(d -> locationName.equalsIgnoreCase(selectedLocation()));
        waitForForecast();
        if (!alreadySelected) {
            // The day boxes re-render once the new city's forecast arrives
            wait.until(d -> !rangesAsText().equals(before));
        }
        return this;
    }

    /** Date (yyyy-MM-dd) to the range text shown on the page, for example "2026-12-12" to "6°-15°". */
    public Map<String, String> dailyRanges() {
        Map<String, String> ranges = new LinkedHashMap<>();
        for (WebElement day : driver.findElements(DAY_BOXES)) {
            String text = (String) ((JavascriptExecutor) driver)
                    .executeScript("return arguments[0].textContent.trim();", day.findElement(TEMP_RANGE));
            ranges.put(day.getAttribute("data-day-index"), text.replace(" ", ""));
        }
        return ranges;
    }

    private String rangesAsText() {
        return driver.findElements(DAY_BOXES).isEmpty() ? "" : dailyRanges().toString();
    }

    private void waitForForecast() {
        wait.until(d -> {
            List<WebElement> days = d.findElements(DAY_BOXES);
            return !days.isEmpty() && days.get(0).findElement(TEMP_RANGE).getAttribute("textContent").contains("°");
        });
    }

    private void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }
}

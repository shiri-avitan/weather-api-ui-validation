package com.shiri.weather.tests;

import com.shiri.weather.api.DailyForecast;
import com.shiri.weather.api.ImsApiClient;
import com.shiri.weather.pages.ImsHomePage;
import com.shiri.weather.utils.Config;
import com.shiri.weather.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.LocalDate;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

/**
 * Checks that what the IMS website shows matches what the IMS API returns:
 * for each city, every day's "min°-max°" on the page must equal the API's numbers.
 */
public class ApiVsUiTests {

    private WebDriver driver;
    private ImsHomePage homePage;
    private ImsApiClient api;

    @BeforeClass
    public void setUp() {
        api = new ImsApiClient(Config.baseUrl());
        driver = DriverFactory.createChrome();
        homePage = new ImsHomePage(driver, Config.baseUrl()).open();
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @DataProvider(name = "cities")
    public Object[][] cities() {
        return Cities.ALL;
    }

    @Test(description = "The page opens with Jerusalem as the default forecast location")
    public void defaultLocationIsJerusalem() {
        assertEquals(homePage.selectedLocation(), "Jerusalem");
    }

    @Test(dataProvider = "cities", dependsOnMethods = "defaultLocationIsJerusalem",
            description = "Every forecast day on the website matches the API")
    public void websiteForecastMatchesApi(int locationId, String name) {
        homePage.selectLocation(name);
        Map<String, String> shownOnPage = homePage.dailyRanges();
        Map<LocalDate, DailyForecast> fromApi = api.getDailyForecast(locationId);

        assertFalse(shownOnPage.isEmpty(), name + ": no forecast days on the page");

        SoftAssert soft = new SoftAssert();
        shownOnPage.forEach((date, range) -> {
            DailyForecast apiDay = fromApi.get(LocalDate.parse(date));
            soft.assertNotNull(apiDay, name + " " + date + " is on the page but not in the API");
            if (apiDay != null) {
                soft.assertEquals(range, apiDay.asDisplayedRange(), name + " " + date + " page vs API");
            }
        });
        soft.assertAll();
    }
}

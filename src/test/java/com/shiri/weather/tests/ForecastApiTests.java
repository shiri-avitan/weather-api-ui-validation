package com.shiri.weather.tests;

import com.shiri.weather.api.DailyForecast;
import com.shiri.weather.api.ImsApiClient;
import com.shiri.weather.utils.Config;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/** API-only checks on the IMS forecast endpoints. */
public class ForecastApiTests {

    private ImsApiClient api;

    @BeforeClass
    public void setUp() {
        api = new ImsApiClient(Config.baseUrl());
    }

    @DataProvider(name = "cities")
    public Object[][] cities() {
        return Cities.ALL;
    }

    @Test(description = "The locations list returns the main cities with coordinates inside Israel")
    public void locationsListContainsMainCities() {
        Response response = api.getLocationsResponse();
        assertEquals(response.statusCode(), 200);
        assertTrue(response.contentType().contains("application/json"), "Content-Type: " + response.contentType());

        for (Object[] city : Cities.ALL) {
            String id = String.valueOf(city[0]);
            String name = (String) city[1];
            Map<String, Object> location = response.jsonPath().getMap("data." + id);
            assertNotNull(location, "Location " + id + " is missing");
            assertEquals(location.get("name"), name, "Name of location " + id);

            double lat = Double.parseDouble(String.valueOf(location.get("lat")));
            double lon = Double.parseDouble(String.valueOf(location.get("lon")));
            assertTrue(lat > 29 && lat < 34, name + " latitude " + lat);
            assertTrue(lon > 34 && lon < 36, name + " longitude " + lon);
        }
    }

    @Test(dataProvider = "cities", description = "The forecast covers at least 5 consecutive days")
    public void forecastCoversConsecutiveDays(int locationId, String name) {
        List<LocalDate> dates = new ArrayList<>(api.getDailyForecast(locationId).keySet());

        assertTrue(dates.size() >= 5, name + " has only " + dates.size() + " forecast days");
        for (int i = 1; i < dates.size(); i++) {
            assertEquals(dates.get(i), dates.get(i - 1).plusDays(1), name + ": days are not consecutive");
        }
    }

    @Test(dataProvider = "cities", description = "Every day has min <= max and realistic values for Israel")
    public void temperaturesAreValid(int locationId, String name) {
        for (DailyForecast day : api.getDailyForecast(locationId).values()) {
            assertTrue(day.minTemperature() <= day.maxTemperature(), name + " " + day);
            assertTrue(day.minTemperature() >= -15 && day.maxTemperature() <= 55, name + " out of range: " + day);
        }
    }

    @Test(description = "An unknown location id has no daily forecast")
    public void unknownLocationHasNoDailyForecast() {
        Response response = api.getForecastResponse("99999");
        // Note: the API answers 200 (not 404) and returns only the country-wide text
        assertEquals(response.statusCode(), 200);
        assertFalse(response.jsonPath().getMap("data").isEmpty(), "Country forecast is expected");
        assertTrue(ImsApiClient.parseDaily(response.jsonPath()).isEmpty(), "No city forecast is expected for id 99999");
    }
}

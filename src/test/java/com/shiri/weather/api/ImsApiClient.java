package com.shiri.weather.api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Thin client for the public Israel Meteorological Service (IMS) JSON endpoints
 * that the ims.gov.il website itself uses.
 */
public class ImsApiClient {

    private final RequestSpecification spec;

    public ImsApiClient(String baseUrl) {
        this.spec = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .addHeader("User-Agent", "Mozilla/5.0 (weather-api-ui-validation tests)")
                .addHeader("Accept", "application/json")
                .log(LogDetail.URI)
                .build();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /** GET /en/forecast_data/{locationId} */
    public Response getForecastResponse(String locationId) {
        return given(spec).pathParam("lid", locationId).get("/en/forecast_data/{lid}");
    }

    /** GET /en/locations_info */
    public Response getLocationsResponse() {
        return given(spec).get("/en/locations_info");
    }

    /** Daily min/max per date for a location, in the order the API returns them. */
    public Map<LocalDate, DailyForecast> getDailyForecast(int locationId) {
        Response response = getForecastResponse(String.valueOf(locationId));
        response.then().statusCode(200);
        return parseDaily(response.jsonPath());
    }

    public static Map<LocalDate, DailyForecast> parseDaily(JsonPath json) {
        Map<String, Map<String, Object>> days = json.getMap("data");
        Map<LocalDate, DailyForecast> result = new LinkedHashMap<>();
        days.forEach((date, day) -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> daily = (Map<String, Object>) day.get("daily");
            if (daily != null) {
                result.put(LocalDate.parse(date), new DailyForecast(
                        LocalDate.parse(date),
                        Integer.parseInt(String.valueOf(daily.get("minimum_temperature"))),
                        Integer.parseInt(String.valueOf(daily.get("maximum_temperature")))));
            }
        });
        return result;
    }
}

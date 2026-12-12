package com.shiri.weather.api;

import java.time.LocalDate;

/** One day of forecast for one location, as the IMS API returns it. */
public record DailyForecast(LocalDate date, int minTemperature, int maxTemperature) {

    /** The same text the IMS website shows for a day, for example "6°-15°". */
    public String asDisplayedRange() {
        return minTemperature + "°-" + maxTemperature + "°";
    }
}

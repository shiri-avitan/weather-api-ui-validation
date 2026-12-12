package com.shiri.weather.utils;

/** Settings that can be changed with -D flags, for example: mvn test -Dheadless=false */
public final class Config {

    private Config() {
    }

    public static String baseUrl() {
        return System.getProperty("baseUrl", "https://ims.gov.il");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(System.getProperty("headless", "true"));
    }
}

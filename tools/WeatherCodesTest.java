package com.softstar.glaswetter;

public final class WeatherCodesTest {
    public static void main(String[] args) {
        require("☀".equals(WeatherCodes.icon(0, true)), "Tagessonne");
        require("☾".equals(WeatherCodes.icon(0, false)), "Nachtsymbol");
        require("Regen".equals(WeatherCodes.description(63)), "Regenbeschreibung");
        require("⚡".equals(WeatherCodes.icon(95, true)), "Gewittersymbol");
        require("Gewitter mit Hagel".equals(WeatherCodes.description(99)), "Hagelbeschreibung");
        System.out.println("WeatherCodesTest: 5/5 erfolgreich");
    }

    private static void require(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
    }
}

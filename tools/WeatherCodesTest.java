package com.softstar.glaswetter;
public final class WeatherCodesTest {
    public static void main(String[] args){require("Klar".equals(WeatherCodes.description(0)),"Klar");require("Regen".equals(WeatherCodes.description(63)),"Regen");require("Gewitter mit Hagel".equals(WeatherCodes.description(99)),"Hagel");System.out.println("WeatherCodesTest: 3/3 erfolgreich");}
    private static void require(boolean ok,String name){if(!ok)throw new AssertionError(name);}
}

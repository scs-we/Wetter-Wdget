package com.softstar.glaswetter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class WeatherData {
    static final class Day {
        final String name;
        final int code;
        final double high;
        final double low;

        Day(String name, int code, double high, double low) {
            this.name = name;
            this.code = code;
            this.high = high;
            this.low = low;
        }
    }

    final double temperature;
    final double feelsLike;
    final int currentCode;
    final boolean isDay;
    final double todayHigh;
    final double todayLow;
    final List<Day> forecast;

    private WeatherData(double temperature, double feelsLike, int currentCode, boolean isDay,
                        double todayHigh, double todayLow, List<Day> forecast) {
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.currentCode = currentCode;
        this.isDay = isDay;
        this.todayHigh = todayHigh;
        this.todayLow = todayLow;
        this.forecast = forecast;
    }

    static WeatherData fromJson(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONObject current = root.getJSONObject("current");
        JSONObject daily = root.getJSONObject("daily");
        JSONArray dates = daily.getJSONArray("time");
        JSONArray codes = daily.getJSONArray("weather_code");
        JSONArray highs = daily.getJSONArray("temperature_2m_max");
        JSONArray lows = daily.getJSONArray("temperature_2m_min");

        List<Day> days = new ArrayList<>();
        int count = Math.min(6, Math.min(dates.length(), Math.min(codes.length(), Math.min(highs.length(), lows.length()))));
        for (int i = 1; i < count; i++) {
            LocalDate date = LocalDate.parse(dates.getString(i));
            String dayName = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.GERMAN).replace(".", "");
            days.add(new Day(dayName, codes.getInt(i), highs.getDouble(i), lows.getDouble(i)));
        }
        return new WeatherData(
                current.getDouble("temperature_2m"),
                current.getDouble("apparent_temperature"),
                current.getInt("weather_code"),
                current.optInt("is_day", 1) == 1,
                highs.getDouble(0),
                lows.getDouble(0),
                days);
    }
}

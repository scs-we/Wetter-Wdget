package com.softstar.glaswetter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

final class WeatherApi {
    private static final String USER_AGENT = "GlasWetter/1.0 Android";

    static final class LocationResult {
        final String name;
        final String admin1;
        final String country;
        final double latitude;
        final double longitude;

        LocationResult(String name, String admin1, String country, double latitude, double longitude) {
            this.name = name;
            this.admin1 = admin1;
            this.country = country;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        String label() {
            StringBuilder label = new StringBuilder(name);
            if (!admin1.isBlank() && !admin1.equalsIgnoreCase(name)) label.append(", ").append(admin1);
            if (!country.isBlank()) label.append(", ").append(country);
            return label.toString();
        }
    }

    private WeatherApi() {}

    static List<LocationResult> searchLocations(String query) throws Exception {
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = "https://geocoding-api.open-meteo.com/v1/search?name=" + encoded
                + "&count=8&language=de&format=json";
        JSONObject root = new JSONObject(get(url));
        JSONArray results = root.optJSONArray("results");
        List<LocationResult> locations = new ArrayList<>();
        if (results == null) return locations;
        for (int i = 0; i < results.length(); i++) {
            JSONObject item = results.getJSONObject(i);
            locations.add(new LocationResult(
                    item.optString("name", "Unbekannter Ort"),
                    item.optString("admin1", ""),
                    item.optString("country", ""),
                    item.getDouble("latitude"),
                    item.getDouble("longitude")));
        }
        return locations;
    }

    static String fetchForecast(double latitude, double longitude) throws Exception {
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,apparent_temperature,is_day,weather_code"
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                + "&timezone=auto&forecast_days=6";
        return get(url);
    }

    private static String get(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(8_000);
        connection.setReadTimeout(8_000);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", USER_AGENT);
        try {
            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String body = readAll(stream);
            if (status < 200 || status >= 300) {
                throw new IOException("Wetterdienst antwortet mit HTTP " + status);
            }
            return body;
        } finally {
            connection.disconnect();
        }
    }

    private static String readAll(InputStream stream) throws IOException {
        if (stream == null) return "";
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) result.append(line);
        }
        return result.toString();
    }
}

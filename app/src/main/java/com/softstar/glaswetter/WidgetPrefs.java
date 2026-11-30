package com.softstar.glaswetter;

import android.content.Context;
import android.content.SharedPreferences;

final class WidgetPrefs {
    private static final String PREFS = "glaswetter_widgets";

    private WidgetPrefs() {}

    static void saveLocation(Context context, int widgetId, WeatherApi.LocationResult location) {
        prefs(context).edit()
                .putString(key(widgetId, "city"), location.label())
                .putLong(key(widgetId, "lat"), Double.doubleToRawLongBits(location.latitude))
                .putLong(key(widgetId, "lon"), Double.doubleToRawLongBits(location.longitude))
                .apply();
    }

    static boolean hasLocation(Context context, int widgetId) {
        return prefs(context).contains(key(widgetId, "lat"));
    }

    static String city(Context context, int widgetId) {
        return prefs(context).getString(key(widgetId, "city"), "Ort auswählen");
    }

    static double latitude(Context context, int widgetId) {
        return Double.longBitsToDouble(prefs(context).getLong(key(widgetId, "lat"), 0L));
    }

    static double longitude(Context context, int widgetId) {
        return Double.longBitsToDouble(prefs(context).getLong(key(widgetId, "lon"), 0L));
    }

    static void saveForecast(Context context, int widgetId, String json, long updatedAt) {
        prefs(context).edit()
                .putString(key(widgetId, "forecast"), json)
                .putLong(key(widgetId, "updated"), updatedAt)
                .apply();
    }

    static String forecast(Context context, int widgetId) {
        return prefs(context).getString(key(widgetId, "forecast"), null);
    }

    static long updatedAt(Context context, int widgetId) {
        return prefs(context).getLong(key(widgetId, "updated"), 0L);
    }

    static void delete(Context context, int widgetId) {
        SharedPreferences.Editor editor = prefs(context).edit();
        for (String suffix : new String[]{"city", "lat", "lon", "forecast", "updated"}) {
            editor.remove(key(widgetId, suffix));
        }
        editor.apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String key(int widgetId, String suffix) {
        return "widget_" + widgetId + "_" + suffix;
    }
}

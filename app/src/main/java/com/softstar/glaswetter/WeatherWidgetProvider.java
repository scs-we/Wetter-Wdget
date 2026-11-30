package com.softstar.glaswetter;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class WeatherWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "com.softstar.glaswetter.REFRESH";
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static final int[] DAY_NAMES = {R.id.day1_name, R.id.day2_name, R.id.day3_name, R.id.day4_name, R.id.day5_name};
    private static final int[] DAY_ICONS = {R.id.day1_icon, R.id.day2_icon, R.id.day3_icon, R.id.day4_icon, R.id.day5_icon};
    private static final int[] DAY_TEMPS = {R.id.day1_temp, R.id.day2_temp, R.id.day3_temp, R.id.day4_temp, R.id.day5_temp};

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ACTION_REFRESH.equals(intent.getAction())) {
            int widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                refreshAsync(context, new int[]{widgetId});
            }
            return;
        }
        super.onReceive(context, intent);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] widgetIds) {
        for (int widgetId : widgetIds) renderCachedOrLoading(context, manager, widgetId);
        refreshAsync(context, widgetIds);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int widgetId, Bundle newOptions) {
        renderCachedOrLoading(context, manager, widgetId);
    }

    @Override
    public void onDeleted(Context context, int[] widgetIds) {
        for (int widgetId : widgetIds) WidgetPrefs.delete(context, widgetId);
    }

    static void requestUpdate(Context context, int widgetId) {
        Intent intent = new Intent(context, WeatherWidgetProvider.class)
                .setAction(ACTION_REFRESH)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        context.sendBroadcast(intent);
    }

    private void refreshAsync(Context context, int[] widgetIds) {
        final PendingResult pending = goAsync();
        Context appContext = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            try {
                AppWidgetManager manager = AppWidgetManager.getInstance(appContext);
                for (int widgetId : widgetIds) refreshOne(appContext, manager, widgetId);
            } finally {
                pending.finish();
            }
        });
    }

    private static void refreshOne(Context context, AppWidgetManager manager, int widgetId) {
        if (!WidgetPrefs.hasLocation(context, widgetId)) {
            renderNotConfigured(context, manager, widgetId);
            return;
        }
        try {
            String json = WeatherApi.fetchForecast(
                    WidgetPrefs.latitude(context, widgetId),
                    WidgetPrefs.longitude(context, widgetId));
            WeatherData data = WeatherData.fromJson(json);
            long now = System.currentTimeMillis();
            WidgetPrefs.saveForecast(context, widgetId, json, now);
            renderWeather(context, manager, widgetId, data, now, false);
        } catch (Exception exception) {
            String cached = WidgetPrefs.forecast(context, widgetId);
            if (cached != null) {
                try {
                    renderWeather(context, manager, widgetId, WeatherData.fromJson(cached),
                            WidgetPrefs.updatedAt(context, widgetId), true);
                    return;
                } catch (Exception ignored) {
                    // Fällt auf die klare Fehleransicht zurück.
                }
            }
            renderError(context, manager, widgetId);
        }
    }

    private static void renderCachedOrLoading(Context context, AppWidgetManager manager, int widgetId) {
        if (!WidgetPrefs.hasLocation(context, widgetId)) {
            renderNotConfigured(context, manager, widgetId);
            return;
        }
        String cached = WidgetPrefs.forecast(context, widgetId);
        if (cached != null) {
            try {
                renderWeather(context, manager, widgetId, WeatherData.fromJson(cached),
                        WidgetPrefs.updatedAt(context, widgetId), false);
                return;
            } catch (Exception ignored) {
                // Cache ungültig: Ladeansicht anzeigen.
            }
        }
        RemoteViews views = baseViews(context, widgetId);
        views.setTextViewText(R.id.city, WidgetPrefs.city(context, widgetId));
        views.setTextViewText(R.id.current_icon, "…");
        views.setTextViewText(R.id.current_temp, "--°");
        views.setTextViewText(R.id.current_description, "Wetter wird geladen");
        views.setTextViewText(R.id.current_range, "");
        views.setTextViewText(R.id.feels_like, "");
        clearForecast(views);
        views.setTextViewText(R.id.status, "Open-Meteo · lädt …");
        manager.updateAppWidget(widgetId, views);
    }

    private static void renderWeather(Context context, AppWidgetManager manager, int widgetId,
                                      WeatherData data, long updatedAt, boolean stale) {
        RemoteViews views = baseViews(context, widgetId);
        views.setTextViewText(R.id.city, WidgetPrefs.city(context, widgetId));
        views.setTextViewText(R.id.current_icon, WeatherCodes.icon(data.currentCode, data.isDay));
        views.setTextViewText(R.id.current_temp, degrees(data.temperature));
        views.setTextViewText(R.id.current_description, WeatherCodes.description(data.currentCode));
        views.setTextViewText(R.id.current_range, "H " + degrees(data.todayHigh) + "  T " + degrees(data.todayLow));
        views.setTextViewText(R.id.feels_like, "Gefühlt " + degrees(data.feelsLike));

        for (int i = 0; i < 5; i++) {
            if (i < data.forecast.size()) {
                WeatherData.Day day = data.forecast.get(i);
                views.setTextViewText(DAY_NAMES[i], day.name);
                views.setTextViewText(DAY_ICONS[i], WeatherCodes.icon(day.code, true));
                views.setTextViewText(DAY_TEMPS[i], round(day.high) + "°/" + round(day.low) + "°");
                views.setViewVisibility(DAY_NAMES[i], View.VISIBLE);
                views.setViewVisibility(DAY_ICONS[i], View.VISIBLE);
                views.setViewVisibility(DAY_TEMPS[i], View.VISIBLE);
            } else {
                views.setViewVisibility(DAY_NAMES[i], View.INVISIBLE);
                views.setViewVisibility(DAY_ICONS[i], View.INVISIBLE);
                views.setViewVisibility(DAY_TEMPS[i], View.INVISIBLE);
            }
        }
        String prefix = stale ? "Offline · Stand " : "Aktualisiert ";
        views.setTextViewText(R.id.status, prefix + time(updatedAt) + " · Open-Meteo");
        manager.updateAppWidget(widgetId, views);
    }

    private static void renderNotConfigured(Context context, AppWidgetManager manager, int widgetId) {
        RemoteViews views = baseViews(context, widgetId);
        views.setTextViewText(R.id.city, "Ort auswählen");
        views.setTextViewText(R.id.current_icon, "⌖");
        views.setTextViewText(R.id.current_temp, "--°");
        views.setTextViewText(R.id.current_description, "Widget einrichten");
        views.setTextViewText(R.id.current_range, "Auf den Ortsnamen tippen");
        views.setTextViewText(R.id.feels_like, "");
        clearForecast(views);
        views.setTextViewText(R.id.status, "Open-Meteo");
        manager.updateAppWidget(widgetId, views);
    }

    private static void renderError(Context context, AppWidgetManager manager, int widgetId) {
        RemoteViews views = baseViews(context, widgetId);
        views.setTextViewText(R.id.city, WidgetPrefs.city(context, widgetId));
        views.setTextViewText(R.id.current_icon, "!");
        views.setTextViewText(R.id.current_temp, "--°");
        views.setTextViewText(R.id.current_description, "Keine Wetterdaten");
        views.setTextViewText(R.id.current_range, "Zum Wiederholen ↻ tippen");
        views.setTextViewText(R.id.feels_like, "");
        clearForecast(views);
        views.setTextViewText(R.id.status, "Verbindung prüfen · Open-Meteo");
        manager.updateAppWidget(widgetId, views);
    }

    private static RemoteViews baseViews(Context context, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_weather);

        Intent refreshIntent = new Intent(context, WeatherWidgetProvider.class)
                .setAction(ACTION_REFRESH)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        PendingIntent refresh = PendingIntent.getBroadcast(context, widgetId * 2, refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.refresh, refresh);

        Intent configureIntent = new Intent(context, ConfigureActivity.class)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        PendingIntent configure = PendingIntent.getActivity(context, widgetId * 2 + 1, configureIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.city, configure);
        return views;
    }

    private static void clearForecast(RemoteViews views) {
        for (int i = 0; i < 5; i++) {
            views.setTextViewText(DAY_NAMES[i], "");
            views.setTextViewText(DAY_ICONS[i], "");
            views.setTextViewText(DAY_TEMPS[i], "");
        }
    }

    private static String degrees(double value) {
        return round(value) + "°";
    }

    private static long round(double value) {
        return Math.round(value);
    }

    private static String time(long timestamp) {
        if (timestamp <= 0) return "--:--";
        DateFormat format = new SimpleDateFormat("HH:mm", Locale.GERMANY);
        return format.format(new Date(timestamp));
    }
}

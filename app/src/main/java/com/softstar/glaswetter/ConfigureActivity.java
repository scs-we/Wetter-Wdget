package com.softstar.glaswetter;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ConfigureActivity extends Activity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private int widgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private EditText searchInput;
    private Button searchButton;
    private ProgressBar progress;
    private TextView message;
    private LinearLayout results;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setResult(RESULT_CANCELED);
        setContentView(R.layout.activity_configure);

        widgetId = getIntent().getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID);
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }

        searchInput = findViewById(R.id.search_input);
        searchButton = findViewById(R.id.search_button);
        progress = findViewById(R.id.progress);
        message = findViewById(R.id.message);
        results = findViewById(R.id.results);
        TextView currentSelection = findViewById(R.id.current_selection);

        if (WidgetPrefs.hasLocation(this, widgetId)) {
            currentSelection.setText("Aktuell: " + WidgetPrefs.city(this, widgetId));
            currentSelection.setVisibility(View.VISIBLE);
        }

        searchButton.setOnClickListener(v -> search());
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                search();
                return true;
            }
            return false;
        });
    }

    private void search() {
        String query = searchInput.getText().toString().trim();
        if (query.length() < 2) {
            message.setText("Bitte mindestens zwei Zeichen eingeben.");
            return;
        }
        setLoading(true);
        results.removeAllViews();
        executor.execute(() -> {
            try {
                List<WeatherApi.LocationResult> locations = WeatherApi.searchLocations(query);
                runOnUiThread(() -> showResults(locations));
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    setLoading(false);
                    message.setText("Ortssuche nicht erreichbar. Bitte Internetverbindung prüfen.");
                });
            }
        });
    }

    private void showResults(List<WeatherApi.LocationResult> locations) {
        setLoading(false);
        if (locations.isEmpty()) {
            message.setText("Kein passender Ort gefunden.");
            return;
        }
        message.setText("Ort auswählen:");
        int margin = Math.round(8 * getResources().getDisplayMetrics().density);
        for (WeatherApi.LocationResult location : locations) {
            Button item = new Button(this);
            item.setAllCaps(false);
            item.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            item.setText(location.label());
            item.setTextColor(getColor(R.color.ink));
            item.setTextSize(15);
            item.setBackgroundResource(R.drawable.result_background);
            item.setPadding(margin * 2, margin, margin * 2, margin);
            item.setOnClickListener(v -> select(location));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    Math.round(58 * getResources().getDisplayMetrics().density));
            params.topMargin = margin;
            results.addView(item, params);
        }
    }

    private void select(WeatherApi.LocationResult location) {
        WidgetPrefs.saveLocation(this, widgetId, location);
        WeatherWidgetProvider.requestUpdate(this, widgetId);
        Intent result = new Intent();
        result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        setResult(RESULT_OK, result);
        finish();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        searchButton.setEnabled(!loading);
        message.setText(loading ? "Suche läuft …" : "");
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}

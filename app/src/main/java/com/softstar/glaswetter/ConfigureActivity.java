package com.softstar.glaswetter;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.List;
import java.util.concurrent.*;

public final class ConfigureActivity extends Activity {
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private int widgetId=AppWidgetManager.INVALID_APPWIDGET_ID;
    private boolean appMode;
    private EditText searchInput;private Button searchButton;private ProgressBar progress;private TextView message;private LinearLayout results;
    @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_configure);widgetId=getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,AppWidgetManager.INVALID_APPWIDGET_ID);appMode=widgetId==AppWidgetManager.INVALID_APPWIDGET_ID;if(!appMode)setResult(RESULT_CANCELED);
        searchInput=findViewById(R.id.search_input);searchButton=findViewById(R.id.search_button);progress=findViewById(R.id.progress);message=findViewById(R.id.message);results=findViewById(R.id.results);TextView current=findViewById(R.id.current_selection);current.setText("Aktuell: "+(appMode?WidgetPrefs.globalCity(this):WidgetPrefs.city(this,widgetId)));
        searchButton.setOnClickListener(v->search());searchInput.setOnEditorActionListener((v,a,e)->{if(a==EditorInfo.IME_ACTION_SEARCH){search();return true;}return false;});}
    private void search(){String q=searchInput.getText().toString().trim();if(q.length()<2){message.setText("Bitte mindestens zwei Zeichen eingeben.");return;}setLoading(true);results.removeAllViews();executor.execute(()->{try{List<WeatherApi.LocationResult> list=WeatherApi.searchLocations(q);runOnUiThread(()->showResults(list));}catch(Exception e){runOnUiThread(()->{setLoading(false);message.setText("Ortssuche nicht erreichbar. Bitte Internetverbindung prüfen.");});}});}
    private void showResults(List<WeatherApi.LocationResult> list){setLoading(false);if(list.isEmpty()){message.setText("Kein passender Ort gefunden.");return;}message.setText("Ort auswählen:");int margin=Math.round(8*getResources().getDisplayMetrics().density);for(WeatherApi.LocationResult l:list){Button item=new Button(this);item.setAllCaps(false);item.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);item.setText(l.label());item.setTextColor(getColor(R.color.ink));item.setTextSize(16);item.setBackgroundResource(R.drawable.result_background);item.setPadding(margin*2,margin,margin*2,margin);item.setOnClickListener(v->select(l));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,Math.round(60*getResources().getDisplayMetrics().density));p.topMargin=margin;results.addView(item,p);}}
    private void select(WeatherApi.LocationResult l){if(appMode){WidgetPrefs.saveGlobalLocation(this,l);WeatherWidgetProvider.requestUpdateAll(this);setResult(RESULT_OK);}else{WidgetPrefs.saveLocation(this,widgetId,l);WeatherWidgetProvider.requestUpdate(this,widgetId);Intent result=new Intent();result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId);setResult(RESULT_OK,result);}finish();}
    private void setLoading(boolean loading){progress.setVisibility(loading?View.VISIBLE:View.GONE);searchButton.setEnabled(!loading);message.setText(loading?"Suche läuft …":"");}
    @Override protected void onDestroy(){executor.shutdownNow();super.onDestroy();}
}

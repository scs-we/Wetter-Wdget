package com.softstar.glaswetter;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

public final class MainActivity extends Activity {
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private static final int[] H_TIME={R.id.h1_time,R.id.h2_time,R.id.h3_time,R.id.h4_time,R.id.h5_time,R.id.h6_time,R.id.h7_time,R.id.h8_time};
    private static final int[] H_ICON={R.id.h1_icon,R.id.h2_icon,R.id.h3_icon,R.id.h4_icon,R.id.h5_icon,R.id.h6_icon,R.id.h7_icon,R.id.h8_icon};
    private static final int[] H_TEMP={R.id.h1_temp,R.id.h2_temp,R.id.h3_temp,R.id.h4_temp,R.id.h5_temp,R.id.h6_temp,R.id.h7_temp,R.id.h8_temp};
    private static final int[] H_RAIN={R.id.h1_rain,R.id.h2_rain,R.id.h3_rain,R.id.h4_rain,R.id.h5_rain,R.id.h6_rain,R.id.h7_rain,R.id.h8_rain};
    private static final int[] D_NAME={R.id.day1_name,R.id.day2_name,R.id.day3_name,R.id.day4_name,R.id.day5_name},D_DATE={R.id.day1_date,R.id.day2_date,R.id.day3_date,R.id.day4_date,R.id.day5_date},D_ICON={R.id.day1_icon,R.id.day2_icon,R.id.day3_icon,R.id.day4_icon,R.id.day5_icon},D_TEMP={R.id.day1_temp,R.id.day2_temp,R.id.day3_temp,R.id.day4_temp,R.id.day5_temp},D_DESC={R.id.day1_description,R.id.day2_description,R.id.day3_description,R.id.day4_description,R.id.day5_description};
    @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_main);findViewById(R.id.change_location).setOnClickListener(v->startActivity(new Intent(this,ConfigureActivity.class)));findViewById(R.id.go_home).setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_HOME);i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);});findViewById(R.id.refresh).setOnClickListener(v->load());}
    @Override protected void onResume(){super.onResume();load();}
    private void load(){setText(R.id.city,WidgetPrefs.globalCity(this));setText(R.id.date,WeatherWidgetProvider.germanDate());setText(R.id.current_description,"Live-Wetter wird geladen");setText(R.id.status,"Live-Daten · Open-Meteo · lädt …");String cached=WidgetPrefs.globalForecast(this);if(cached!=null)try{render(WeatherData.fromJson(cached),WidgetPrefs.globalUpdatedAt(this),false);}catch(Exception ignored){}executor.execute(()->{try{String json=WeatherApi.fetchForecast(WidgetPrefs.globalLatitude(this),WidgetPrefs.globalLongitude(this));WeatherData data=WeatherData.fromJson(json);long now=System.currentTimeMillis();WidgetPrefs.saveGlobalForecast(this,json,now);runOnUiThread(()->render(data,now,false));}catch(Exception e){runOnUiThread(()->{String c=WidgetPrefs.globalForecast(this);if(c!=null)try{render(WeatherData.fromJson(c),WidgetPrefs.globalUpdatedAt(this),true);return;}catch(Exception ignored){}setText(R.id.current_description,"Keine Wetterdaten");setText(R.id.status,"Verbindung prüfen · Open-Meteo");});}});}
    private void render(WeatherData d,long updated,boolean stale){setText(R.id.city,WidgetPrefs.globalCity(this));setText(R.id.date,WeatherWidgetProvider.germanDate());setText(R.id.current_temp,deg(d.temperature));setText(R.id.current_description,WeatherCodes.description(d.currentCode));setText(R.id.current_details,"Gefühlt "+deg(d.feelsLike)+"  •  "+deg(d.todayHigh)+" / "+deg(d.todayLow)+"\nFeuchte "+d.humidity+" %  •  Wind "+Math.round(d.windSpeed)+" km/h");((ImageView)findViewById(R.id.current_icon)).setImageResource(WeatherCodes.image(d.currentCode,d.isDay));for(int i=0;i<8;i++){if(i<d.hours.size()){WeatherData.Hour h=d.hours.get(i);setText(H_TIME[i],i==0?"JETZT":h.time);((ImageView)findViewById(H_ICON[i])).setImageResource(WeatherCodes.image(h.code,h.isDay));setText(H_TEMP[i],deg(h.temperature));setText(H_RAIN[i],"💧 "+h.rainChance+"%");}}for(int i=0;i<5;i++){if(i<d.forecast.size()){WeatherData.Day x=d.forecast.get(i);setText(D_NAME[i],x.name);setText(D_DATE[i],x.date);((ImageView)findViewById(D_ICON[i])).setImageResource(WeatherCodes.image(x.code,true));setText(D_TEMP[i],deg(x.high)+" / "+deg(x.low));setText(D_DESC[i],WeatherCodes.description(x.code));}}setText(R.id.status,(stale?"Offline · Stand ":"Aktualisiert ")+new SimpleDateFormat("HH:mm",Locale.GERMANY).format(new Date(updated))+" · Live-Daten von Open-Meteo");}
    private void setText(int id,String text){((TextView)findViewById(id)).setText(text);}private static String deg(double x){return Math.round(x)+"°";}
    @Override protected void onDestroy(){executor.shutdownNow();super.onDestroy();}
}

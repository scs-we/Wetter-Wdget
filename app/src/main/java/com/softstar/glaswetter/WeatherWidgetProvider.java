package com.softstar.glaswetter;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.*;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public final class WeatherWidgetProvider extends AppWidgetProvider {
    static final String ACTION_REFRESH="com.softstar.glaswetter.REFRESH";
    private static final ExecutorService EXECUTOR=Executors.newFixedThreadPool(2);
    private static final int[] H_TIME={R.id.h1_time,R.id.h2_time,R.id.h3_time,R.id.h4_time,R.id.h5_time,R.id.h6_time,R.id.h7_time,R.id.h8_time};
    private static final int[] H_ICON={R.id.h1_icon,R.id.h2_icon,R.id.h3_icon,R.id.h4_icon,R.id.h5_icon,R.id.h6_icon,R.id.h7_icon,R.id.h8_icon};
    private static final int[] H_TEMP={R.id.h1_temp,R.id.h2_temp,R.id.h3_temp,R.id.h4_temp,R.id.h5_temp,R.id.h6_temp,R.id.h7_temp,R.id.h8_temp};
    private static final int[] H_RAIN={R.id.h1_rain,R.id.h2_rain,R.id.h3_rain,R.id.h4_rain,R.id.h5_rain,R.id.h6_rain,R.id.h7_rain,R.id.h8_rain};
    private static final int[] D_NAME={R.id.day1_name,R.id.day2_name,R.id.day3_name,R.id.day4_name,R.id.day5_name};
    private static final int[] D_DATE={R.id.day1_date,R.id.day2_date,R.id.day3_date,R.id.day4_date,R.id.day5_date};
    private static final int[] D_ICON={R.id.day1_icon,R.id.day2_icon,R.id.day3_icon,R.id.day4_icon,R.id.day5_icon};
    private static final int[] D_TEMP={R.id.day1_temp,R.id.day2_temp,R.id.day3_temp,R.id.day4_temp,R.id.day5_temp};
    private static final int[] D_DESC={R.id.day1_description,R.id.day2_description,R.id.day3_description,R.id.day4_description,R.id.day5_description};

    @Override public void onReceive(Context context,Intent intent){
        if(ACTION_REFRESH.equals(intent.getAction())){
            int id=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,AppWidgetManager.INVALID_APPWIDGET_ID);
            if(id!=AppWidgetManager.INVALID_APPWIDGET_ID) refreshAsync(context,new int[]{id}); else refreshAsync(context,allIds(context));
            return;
        }
        super.onReceive(context,intent);
    }
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)renderCachedOrLoading(c,m,id);refreshAsync(c,ids);}
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle options){renderCachedOrLoading(c,m,id);}
    @Override public void onDeleted(Context c,int[] ids){for(int id:ids)WidgetPrefs.delete(c,id);}

    static void requestUpdate(Context c,int id){c.sendBroadcast(new Intent(c,WeatherWidgetProvider.class).setAction(ACTION_REFRESH).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));}
    static void requestUpdateAll(Context c){c.sendBroadcast(new Intent(c,WeatherWidgetProvider.class).setAction(ACTION_REFRESH));}
    private static int[] allIds(Context c){return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,WeatherWidgetProvider.class));}

    private void refreshAsync(Context context,int[] ids){
        final PendingResult pending=goAsync(); Context app=context.getApplicationContext();
        EXECUTOR.execute(()->{try{AppWidgetManager manager=AppWidgetManager.getInstance(app);for(int id:ids)refreshOne(app,manager,id);}finally{pending.finish();}});
    }
    private static void refreshOne(Context c,AppWidgetManager m,int id){
        try{
            String json=WeatherApi.fetchForecast(WidgetPrefs.latitude(c,id),WidgetPrefs.longitude(c,id));
            WeatherData data=WeatherData.fromJson(json);long now=System.currentTimeMillis();WidgetPrefs.saveForecast(c,id,json,now);renderWeather(c,m,id,data,now,false);
        }catch(Exception ex){String cached=WidgetPrefs.forecast(c,id);if(cached!=null)try{renderWeather(c,m,id,WeatherData.fromJson(cached),WidgetPrefs.updatedAt(c,id),true);return;}catch(Exception ignored){}renderError(c,m,id);}
    }
    private static void renderCachedOrLoading(Context c,AppWidgetManager m,int id){
        String cached=WidgetPrefs.forecast(c,id);if(cached!=null)try{renderWeather(c,m,id,WeatherData.fromJson(cached),WidgetPrefs.updatedAt(c,id),false);return;}catch(Exception ignored){}
        RemoteViews v=baseViews(c,id);v.setTextViewText(R.id.city,WidgetPrefs.city(c,id));v.setTextViewText(R.id.date,germanDate());v.setTextViewText(R.id.current_temp,"--°");v.setTextViewText(R.id.current_description,"Live-Wetter wird geladen");v.setTextViewText(R.id.current_details,"Open-Meteo wird abgerufen …");v.setImageViewResource(R.id.current_icon,R.drawable.weather_partly_cloudy);clear(v);v.setTextViewText(R.id.status,"Live-Daten · Open-Meteo · lädt …");m.updateAppWidget(id,v);
    }
    private static void renderWeather(Context c,AppWidgetManager m,int id,WeatherData data,long updated,boolean stale){
        RemoteViews v=baseViews(c,id);v.setTextViewText(R.id.city,WidgetPrefs.city(c,id));v.setTextViewText(R.id.date,germanDate());v.setTextViewText(R.id.current_temp,degrees(data.temperature));v.setTextViewText(R.id.current_description,WeatherCodes.description(data.currentCode));v.setTextViewText(R.id.current_details,"Gefühlt "+degrees(data.feelsLike)+"  •  "+degrees(data.todayHigh)+" / "+degrees(data.todayLow)+"\nFeuchte "+data.humidity+" %  •  Wind "+Math.round(data.windSpeed)+" km/h");v.setImageViewResource(R.id.current_icon,WeatherCodes.image(data.currentCode,data.isDay));
        for(int i=0;i<8;i++){if(i<data.hours.size()){WeatherData.Hour h=data.hours.get(i);v.setTextViewText(H_TIME[i],i==0?"JETZT":h.time);v.setImageViewResource(H_ICON[i],WeatherCodes.image(h.code,h.isDay));v.setTextViewText(H_TEMP[i],degrees(h.temperature));v.setTextViewText(H_RAIN[i],"💧 "+h.rainChance+"%");setHourVisibility(v,i,View.VISIBLE);}else setHourVisibility(v,i,View.INVISIBLE);}
        for(int i=0;i<5;i++){if(i<data.forecast.size()){WeatherData.Day d=data.forecast.get(i);v.setTextViewText(D_NAME[i],d.name);v.setTextViewText(D_DATE[i],d.date);v.setImageViewResource(D_ICON[i],WeatherCodes.image(d.code,true));v.setTextViewText(D_TEMP[i],degrees(d.high)+" / "+degrees(d.low));v.setTextViewText(D_DESC[i],WeatherCodes.description(d.code));setDayVisibility(v,i,View.VISIBLE);}else setDayVisibility(v,i,View.INVISIBLE);}
        v.setTextViewText(R.id.status,(stale?"Offline · Stand ":"Aktualisiert ")+time(updated)+" · Live-Daten von Open-Meteo");m.updateAppWidget(id,v);
    }
    private static void renderError(Context c,AppWidgetManager m,int id){RemoteViews v=baseViews(c,id);v.setTextViewText(R.id.city,WidgetPrefs.city(c,id));v.setTextViewText(R.id.date,germanDate());v.setTextViewText(R.id.current_temp,"--°");v.setTextViewText(R.id.current_description,"Keine Wetterdaten");v.setTextViewText(R.id.current_details,"Zum Wiederholen auf ↻ tippen");v.setImageViewResource(R.id.current_icon,R.drawable.weather_cloudy);clear(v);v.setTextViewText(R.id.status,"Verbindung prüfen · Open-Meteo");m.updateAppWidget(id,v);}
    private static RemoteViews baseViews(Context c,int id){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_weather);
        PendingIntent refresh=PendingIntent.getBroadcast(c,id*2,new Intent(c,WeatherWidgetProvider.class).setAction(ACTION_REFRESH).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.refresh,refresh);
        PendingIntent config=PendingIntent.getActivity(c,id*2+1,new Intent(c,ConfigureActivity.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.city,config);
        PendingIntent open=PendingIntent.getActivity(c,id*2+10000,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.widget_root,open);v.setOnClickPendingIntent(R.id.refresh,refresh);v.setOnClickPendingIntent(R.id.city,config);return v;
    }
    private static void clear(RemoteViews v){for(int i=0;i<8;i++){v.setTextViewText(H_TIME[i],"");v.setTextViewText(H_TEMP[i],"");v.setTextViewText(H_RAIN[i],"");}for(int i=0;i<5;i++){v.setTextViewText(D_NAME[i],"");v.setTextViewText(D_DATE[i],"");v.setTextViewText(D_TEMP[i],"");v.setTextViewText(D_DESC[i],"");}}
    private static void setHourVisibility(RemoteViews v,int i,int x){v.setViewVisibility(H_TIME[i],x);v.setViewVisibility(H_ICON[i],x);v.setViewVisibility(H_TEMP[i],x);v.setViewVisibility(H_RAIN[i],x);}
    private static void setDayVisibility(RemoteViews v,int i,int x){v.setViewVisibility(D_NAME[i],x);v.setViewVisibility(D_DATE[i],x);v.setViewVisibility(D_ICON[i],x);v.setViewVisibility(D_TEMP[i],x);v.setViewVisibility(D_DESC[i],x);}
    private static String degrees(double x){return Math.round(x)+"°";}
    private static String time(long ts){return ts<=0?"--:--":new SimpleDateFormat("HH:mm",Locale.GERMANY).format(new Date(ts));}
    static String germanDate(){String s=new SimpleDateFormat("EEEE, d. MMMM",Locale.GERMANY).format(new Date());return Character.toUpperCase(s.charAt(0))+s.substring(1);}
}

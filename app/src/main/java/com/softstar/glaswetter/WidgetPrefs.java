package com.softstar.glaswetter;

import android.content.Context;
import android.content.SharedPreferences;

final class WidgetPrefs {
    private static final String PREFS="glaswetter_widgets";
    private static final String DEFAULT_CITY="München";
    private static final double DEFAULT_LAT=48.1374, DEFAULT_LON=11.5755;
    private WidgetPrefs() {}

    static void saveLocation(Context c,int id,WeatherApi.LocationResult l){prefs(c).edit().putString(key(id,"city"),l.label()).putLong(key(id,"lat"),Double.doubleToRawLongBits(l.latitude)).putLong(key(id,"lon"),Double.doubleToRawLongBits(l.longitude)).apply();}
    static void saveGlobalLocation(Context c,WeatherApi.LocationResult l){prefs(c).edit().putString("global_city",l.label()).putLong("global_lat",Double.doubleToRawLongBits(l.latitude)).putLong("global_lon",Double.doubleToRawLongBits(l.longitude)).apply();}
    static String city(Context c,int id){return prefs(c).getString(key(id,"city"),globalCity(c));}
    static double latitude(Context c,int id){return Double.longBitsToDouble(prefs(c).getLong(key(id,"lat"),Double.doubleToRawLongBits(globalLatitude(c))));}
    static double longitude(Context c,int id){return Double.longBitsToDouble(prefs(c).getLong(key(id,"lon"),Double.doubleToRawLongBits(globalLongitude(c))));}
    static String globalCity(Context c){return prefs(c).getString("global_city",DEFAULT_CITY);}
    static double globalLatitude(Context c){return Double.longBitsToDouble(prefs(c).getLong("global_lat",Double.doubleToRawLongBits(DEFAULT_LAT)));}
    static double globalLongitude(Context c){return Double.longBitsToDouble(prefs(c).getLong("global_lon",Double.doubleToRawLongBits(DEFAULT_LON)));}
    static void saveForecast(Context c,int id,String json,long updated){prefs(c).edit().putString(key(id,"forecast"),json).putLong(key(id,"updated"),updated).apply();}
    static String forecast(Context c,int id){return prefs(c).getString(key(id,"forecast"),null);}
    static long updatedAt(Context c,int id){return prefs(c).getLong(key(id,"updated"),0);}
    static void saveGlobalForecast(Context c,String json,long updated){prefs(c).edit().putString("global_forecast",json).putLong("global_updated",updated).apply();}
    static String globalForecast(Context c){return prefs(c).getString("global_forecast",null);}
    static long globalUpdatedAt(Context c){return prefs(c).getLong("global_updated",0);}
    static void delete(Context c,int id){SharedPreferences.Editor e=prefs(c).edit();for(String s:new String[]{"city","lat","lon","forecast","updated"})e.remove(key(id,s));e.apply();}
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences(PREFS,Context.MODE_PRIVATE);}
    private static String key(int id,String suffix){return "widget_"+id+"_"+suffix;}
}

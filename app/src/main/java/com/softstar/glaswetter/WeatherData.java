package com.softstar.glaswetter;

import org.json.JSONArray;
import org.json.JSONObject;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

final class WeatherData {
    static final class Hour {
        final String time;
        final int code, rainChance;
        final boolean isDay;
        final double temperature;
        Hour(String time,int code,int rainChance,boolean isDay,double temperature){this.time=time;this.code=code;this.rainChance=rainChance;this.isDay=isDay;this.temperature=temperature;}
    }
    static final class Day {
        final String name,date;
        final int code;
        final double high,low;
        Day(String name,String date,int code,double high,double low){this.name=name;this.date=date;this.code=code;this.high=high;this.low=low;}
    }
    final double temperature,feelsLike,windSpeed,todayHigh,todayLow;
    final int humidity,currentCode;
    final boolean isDay;
    final List<Hour> hours;
    final List<Day> forecast;

    private WeatherData(double temperature,double feelsLike,double windSpeed,int humidity,int currentCode,boolean isDay,double todayHigh,double todayLow,List<Hour> hours,List<Day> forecast){
        this.temperature=temperature;this.feelsLike=feelsLike;this.windSpeed=windSpeed;this.humidity=humidity;this.currentCode=currentCode;this.isDay=isDay;this.todayHigh=todayHigh;this.todayLow=todayLow;this.hours=hours;this.forecast=forecast;
    }

    static WeatherData fromJson(String json) throws Exception {
        JSONObject root=new JSONObject(json);
        JSONObject current=root.getJSONObject("current"), hourly=root.getJSONObject("hourly"), daily=root.getJSONObject("daily");
        JSONArray hTimes=hourly.getJSONArray("time"),hTemps=hourly.getJSONArray("temperature_2m"),hRain=hourly.getJSONArray("precipitation_probability"),hCodes=hourly.getJSONArray("weather_code"),hDay=hourly.getJSONArray("is_day");
        LocalDateTime currentTime=LocalDateTime.parse(current.getString("time"));
        LocalDateTime currentHour=currentTime.truncatedTo(ChronoUnit.HOURS);
        int start=0;
        while(start<hTimes.length() && LocalDateTime.parse(hTimes.getString(start)).isBefore(currentHour)) start++;
        List<Hour> hours=new ArrayList<>();
        DateTimeFormatter timeFormat=DateTimeFormatter.ofPattern("HH:mm",Locale.GERMANY);
        int hourCount=Math.min(hTimes.length(),start+8);
        for(int i=start;i<hourCount;i++){
            LocalDateTime t=LocalDateTime.parse(hTimes.getString(i));
            hours.add(new Hour(t.format(timeFormat),hCodes.getInt(i),hRain.optInt(i,0),hDay.optInt(i,1)==1,hTemps.getDouble(i)));
        }
        JSONArray dates=daily.getJSONArray("time"),codes=daily.getJSONArray("weather_code"),highs=daily.getJSONArray("temperature_2m_max"),lows=daily.getJSONArray("temperature_2m_min");
        List<Day> days=new ArrayList<>();
        DateTimeFormatter dateFormat=DateTimeFormatter.ofPattern("d. MMM",Locale.GERMAN);
        int count=Math.min(6,Math.min(dates.length(),Math.min(codes.length(),Math.min(highs.length(),lows.length()))));
        for(int i=1;i<count;i++){
            LocalDate date=LocalDate.parse(dates.getString(i));
            String dayName=date.getDayOfWeek().getDisplayName(TextStyle.SHORT,Locale.GERMAN).replace(".","").toUpperCase(Locale.GERMAN);
            days.add(new Day(dayName,date.format(dateFormat),codes.getInt(i),highs.getDouble(i),lows.getDouble(i)));
        }
        return new WeatherData(current.getDouble("temperature_2m"),current.getDouble("apparent_temperature"),current.optDouble("wind_speed_10m",0),current.optInt("relative_humidity_2m",0),current.getInt("weather_code"),current.optInt("is_day",1)==1,highs.getDouble(0),lows.getDouble(0),hours,days);
    }
}

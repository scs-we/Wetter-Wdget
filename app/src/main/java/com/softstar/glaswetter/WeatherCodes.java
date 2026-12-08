package com.softstar.glaswetter;

public final class WeatherCodes {
    private WeatherCodes() {}
    public static int image(int code, boolean isDay) {
        if(code==0) return isDay?R.drawable.weather_clear_day:R.drawable.weather_clear_night;
        if(code==1||code==2) return isDay?R.drawable.weather_partly_cloudy:R.drawable.weather_cloudy_night;
        if(code==3) return R.drawable.weather_cloudy;
        if(code==45||code==48) return R.drawable.weather_fog;
        if(code>=51&&code<=57) return R.drawable.weather_drizzle;
        if(code>=61&&code<=67) return R.drawable.weather_rain;
        if(code>=71&&code<=77) return R.drawable.weather_snow;
        if(code>=80&&code<=82) return R.drawable.weather_showers;
        if(code==85||code==86) return R.drawable.weather_snow;
        if(code>=95) return R.drawable.weather_thunder;
        return R.drawable.weather_partly_cloudy;
    }
    public static String description(int code) {
        return switch(code){
            case 0->"Klar"; case 1->"Überwiegend klar"; case 2->"Teilweise bewölkt"; case 3->"Bedeckt";
            case 45,48->"Nebel"; case 51,53,55->"Nieselregen"; case 56,57->"Gefrierender Niesel";
            case 61->"Leichter Regen"; case 63->"Regen"; case 65->"Starker Regen"; case 66,67->"Gefrierender Regen";
            case 71->"Leichter Schneefall"; case 73->"Schneefall"; case 75,77->"Starker Schneefall";
            case 80,81,82->"Regenschauer"; case 85,86->"Schneeschauer"; case 95->"Gewitter"; case 96,99->"Gewitter mit Hagel"; default->"Wetter";};
    }
}

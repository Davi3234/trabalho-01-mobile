package com.studyflow.util;

import java.util.Locale;

public final class TimeUtils {

    private TimeUtils() {}

    public static String formatMinutes(int totalMinutes) {
        if (totalMinutes <= 0) return "0min";
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        if (hours == 0) return minutes + "min";
        if (minutes == 0) return hours + "h";
        return hours + "h " + minutes + "min";
    }

    public static String formatMillisToTimer(long millis) {
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    public static int millisToMinutes(long millis) {
        return (int) (millis / 60000);
    }
}

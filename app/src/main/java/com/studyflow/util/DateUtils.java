package com.studyflow.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class DateUtils {

    private static final SimpleDateFormat FMT_DATE = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private static final SimpleDateFormat FMT_DATETIME = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private static final SimpleDateFormat FMT_TIME = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private static final SimpleDateFormat FMT_DAY_LABEL = new SimpleDateFormat("dd/MM", Locale.getDefault());

    private DateUtils() {}

    public static String formatDate(long millis) {
        if (millis == 0) return "-";
        return FMT_DATE.format(new Date(millis));
    }

    public static String formatDateTime(long millis) {
        if (millis == 0) return "-";
        return FMT_DATETIME.format(new Date(millis));
    }

    public static String formatTime(long millis) {
        if (millis == 0) return "-";
        return FMT_TIME.format(new Date(millis));
    }

    public static String formatDayLabel(long millis) {
        if (millis == 0) return "-";
        return FMT_DAY_LABEL.format(new Date(millis));
    }

    public static boolean isSameDay(long millis1, long millis2) {
        Calendar c1 = Calendar.getInstance();
        c1.setTimeInMillis(millis1);
        Calendar c2 = Calendar.getInstance();
        c2.setTimeInMillis(millis2);
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }

    public static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static int calculateStreak(java.util.List<Long> sortedDatesDesc) {
        if (sortedDatesDesc == null || sortedDatesDesc.isEmpty()) return 0;

        long today = startOfDay(System.currentTimeMillis());
        int streak = 0;
        long expected = today;

        for (Long dateMillis : sortedDatesDesc) {
            long dayStart = startOfDay(dateMillis);
            if (dayStart == expected) {
                streak++;
                expected -= TimeUnit.DAYS.toMillis(1);
            } else if (dayStart < expected) {
                break;
            }
        }
        return streak;
    }
}

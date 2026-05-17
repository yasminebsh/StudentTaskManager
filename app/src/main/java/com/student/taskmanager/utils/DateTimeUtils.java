package com.student.taskmanager.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Utility class for date/time formatting and calculations.
 * NOTE: SimpleDateFormat instances are created per-call (not static shared)
 * to avoid thread-safety issues.
 */
public class DateTimeUtils {

    private DateTimeUtils() { /* no instances */ }

    private static SimpleDateFormat dateFormat() {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH);
    }

    private static SimpleDateFormat timeFormat() {
        return new SimpleDateFormat("HH:mm", Locale.FRENCH);
    }

    private static SimpleDateFormat dateTimeFormat() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRENCH);
    }

    private static SimpleDateFormat displayFormat() {
        return new SimpleDateFormat("EEE dd MMM yyyy", Locale.FRENCH);
    }

    public static String formatDate(long millis) {
        return dateFormat().format(new Date(millis));
    }

    public static String formatTime(long millis) {
        return timeFormat().format(new Date(millis));
    }

    public static String formatDateTime(long millis) {
        return dateTimeFormat().format(new Date(millis));
    }

    public static String formatDisplayDate(long millis) {
        return displayFormat().format(new Date(millis));
    }

    public static String getRelativeTime(long millis) {
        long now = System.currentTimeMillis();
        long diff = millis - now;

        if (diff < 0) {
            long absDiff = Math.abs(diff);
            if (absDiff < 60 * 60 * 1000L) {
                return "Il y a " + (absDiff / (60 * 1000L)) + " min";
            } else if (absDiff < 24 * 60 * 60 * 1000L) {
                return "Il y a " + (absDiff / (60 * 60 * 1000L)) + "h";
            } else {
                return "Il y a " + (absDiff / (24 * 60 * 60 * 1000L)) + " jours";
            }
        } else {
            if (diff < 60 * 60 * 1000L) {
                return "Dans " + (diff / (60 * 1000L)) + " min";
            } else if (diff < 24 * 60 * 60 * 1000L) {
                return "Dans " + (diff / (60 * 60 * 1000L)) + "h";
            } else {
                long days = diff / (24 * 60 * 60 * 1000L);
                if (days == 1) return "Demain";
                return "Dans " + days + " jours";
            }
        }
    }

    public static long getStartOfDay(long millis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(millis);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public static long getEndOfDay(long millis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(millis);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    public static boolean isToday(long millis) {
        long startOfToday = getStartOfDay(System.currentTimeMillis());
        long endOfToday   = getEndOfDay(System.currentTimeMillis());
        return millis >= startOfToday && millis <= endOfToday;
    }

    public static boolean isTomorrow(long millis) {
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);
        long startOfTomorrow = getStartOfDay(tomorrow.getTimeInMillis());
        long endOfTomorrow   = getEndOfDay(tomorrow.getTimeInMillis());
        return millis >= startOfTomorrow && millis <= endOfTomorrow;
    }
}

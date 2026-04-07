package com.example.hobbyhours.utils;

import java.util.Locale;

public class FormatUtils {
    public static String formatDuration(long minutes) {
        long hours = minutes / 60;
        long mins = minutes % 60;
        if (hours > 0) {
            return String.format(Locale.getDefault(), "%dh %dm", hours, mins);
        } else {
            return String.format(Locale.getDefault(), "%dm", mins);
        }
    }

    public static String formatDurationDetailed(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, secs);
    }
}

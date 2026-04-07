package com.example.hobbyhours.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    private static SimpleDateFormat getSdf() {
        return new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
    }

    public static String formatNow() {
        return getSdf().format(new Date());
    }

    public static String formatDate(Date date) {
        return getSdf().format(date);
    }

    public static Date parseDate(String dateStr) {
        try {
            return getSdf().parse(dateStr);
        } catch (ParseException e) {
            return new Date();
        }
    }

    public static String getDayName(String dateStr) {
        try {
            Date date = getSdf().parse(dateStr);
            SimpleDateFormat dayFormat = new SimpleDateFormat("EEE, MMM dd", Locale.getDefault());
            return dayFormat.format(date);
        } catch (ParseException e) {
            return "";
        }
    }

    public static boolean isSameDay(Date d1, Date d2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(d1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(d2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    public static String nowTimestamp() {
        return formatNow();
    }

    public static String todayIso() {
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return isoFormat.format(new Date());
    }

    public static String daysAgoIso(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return isoFormat.format(cal.getTime());
    }
}

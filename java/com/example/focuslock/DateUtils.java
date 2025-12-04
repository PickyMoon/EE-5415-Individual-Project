package com.example.focuslock;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DateUtils {

    private static final SimpleDateFormat DAY_FMT = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public static String dayKey(long wallMillis) {
        return DAY_FMT.format(wallMillis);
    }

    // Sunday-start week: return startDayKey and endDayKey (start + 6)
    public static String[] currentWeekDayRangeSundayStart() {
        Calendar c = Calendar.getInstance();
        // 强制周日为起始
        c.setFirstDayOfWeek(Calendar.SUNDAY);

        int dow = c.get(Calendar.DAY_OF_WEEK); // 1=Sunday
        int delta = dow - Calendar.SUNDAY;     // 0 on Sunday
        c.add(Calendar.DAY_OF_MONTH, -delta);  // go to Sunday

        long start = c.getTimeInMillis();
        c.add(Calendar.DAY_OF_MONTH, 6);
        long end = c.getTimeInMillis();

        return new String[]{ dayKey(start), dayKey(end) };
    }

    public static String[] lastNDaysRange(int days) {
        Calendar c = Calendar.getInstance();
        long end = c.getTimeInMillis();
        c.add(Calendar.DAY_OF_MONTH, -(days - 1));
        long start = c.getTimeInMillis();
        return new String[]{ dayKey(start), dayKey(end) };
    }

    public static String mmss(long millis) {
        if (millis < 0) millis = 0;
        long totalSec = millis / 1000;
        long m = totalSec / 60;
        long s = totalSec % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", m, s);
    }

    public static String hhmmss(long millis) {
        if (millis < 0) millis = 0;
        long totalSec = millis / 1000;
        long h = totalSec / 3600;
        long m = (totalSec % 3600) / 60;
        long s = totalSec % 60;
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s);
    }
}

package com.example.heshonit.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** כל התאריכים נשמרים כטקסט בפורמט אחיד, כך שאפשר לסנן אותם לפי טווח. */
public final class Dates {
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final String[] MONTH_NAMES = {"ינואר", "פברואר", "מרץ", "אפריל", "מאי", "יוני",
            "יולי", "אוגוסט", "ספטמבר", "אוקטובר", "נובמבר", "דצמבר"};

    private Dates() {}
    public static String today() {
        return new SimpleDateFormat(DATE_PATTERN, Locale.US).format(new Date());
    }

    /** החודש הנוכחי בפורמט yyyy-MM. */
    public static String currentMonth() {
        return today().substring(0, 7);
    }

    public static String monthStart(String month) { return month + "-01"; }

    /** "מספיק לכל חודש, כי ההשוואה היא לפי טקסט "31. */
    public static String monthEnd(String month) { return month + "-31"; }

    public static String monthLabel(String month) {
        int year = Integer.parseInt(month.substring(0, 4));
        int m = Integer.parseInt(month.substring(5, 7));
        return MONTH_NAMES[m - 1] + " " + year;
    }

    public static String format(int year, int month0, int day) {
        Calendar c = Calendar.getInstance();
        c.set(year, month0, day);
        return new SimpleDateFormat(DATE_PATTERN, Locale.US).format(c.getTime());
    }

    /** מחזיר את זמן היעד באלפיות שנייה (סוף היום), או -1 אם הטקסט לא תקין. */
    public static long endOfDayMillis(String date) {
        try {
            Date d = new SimpleDateFormat(DATE_PATTERN, Locale.US).parse(date);
            Calendar c = Calendar.getInstance();
            c.setTime(d);
            c.set(Calendar.HOUR_OF_DAY, 23);
            c.set(Calendar.MINUTE, 59);
            c.set(Calendar.SECOND, 59);
            return c.getTimeInMillis();
        } catch (Exception e) {
            return -1;
        }
    }
}

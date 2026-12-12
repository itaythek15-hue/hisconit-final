package com.example.heshonit.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** כסף נשמר באגורות (long). ההמרה לשקלים נעשית רק להצגה. */
public final class MoneyFormat {
    private MoneyFormat() {}

    /** "נותן 1250. מחזיר -1 אם הקלט לא תקין "12.50. */
    public static long parseToAgorot(String text) {
        try {
            BigDecimal value = new BigDecimal(text.trim());
            if (value.signum() < 0) return -1;
            return value.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
        } catch (Exception e) {
            return -1;
        }
    }

    public static String format(long agorot) {
        long abs = Math.abs(agorot);
        String sign = agorot < 0 ? "-" : "";
        if (abs % 100 == 0) {
            return String.format(Locale.US, "%s₪%,d", sign, abs / 100);
        }
        return String.format(Locale.US, "%s₪%,.2f", sign, abs / 100.0);
    }
}

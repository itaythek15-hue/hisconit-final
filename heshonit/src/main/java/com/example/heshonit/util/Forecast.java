package com.example.heshonit.util;

import java.util.List;

/**
 * למידת מכונה פשוטה: רגרסיה לינארית (ריבועים פחותים).
 * לומדת את המגמה של ההוצאות מהחודשים הקודמים וחוזה את החודש הבא.
 */
public final class Forecast {
    private Forecast() {}

    public static final class Model {
        public final double slope;
        public final double intercept;

        Model(double slope, double intercept) {
            this.slope = slope;
            this.intercept = intercept;
        }

        /** סכום חזוי באגורות, אף פעם לא שלילי. */
        public long predict(int x) {
            return Math.max(0, Math.round(intercept + slope * x));
        }
    }

    /** yyyy-MM למספר רציף, כדי שחודש חסר לא יעוות את המגמה. */
    public static int monthIndex(String month) {
        return Integer.parseInt(month.substring(0, 4)) * 12 + Integer.parseInt(month.substring(5, 7)) - 1;
    }

    /** מחזיר null כשאין מספיק נתונים (פחות משתי נקודות שונות). */
    public static Model fit(List<Integer> x, List<Long> y) {
        int n = x.size();
        if (n < 2 || n != y.size()) return null;
        double meanX = 0, meanY = 0;
        for (int i = 0; i < n; i++) {
            meanX += x.get(i);
            meanY += y.get(i);
        }
        meanX /= n;
        meanY /= n;
        double num = 0, den = 0;
        for (int i = 0; i < n; i++) {
            double dx = x.get(i) - meanX;
            num += dx * (y.get(i) - meanY);
            den += dx * dx;
        }
        if (den == 0) return null;
        double slope = num / den;
        return new Model(slope, meanY - slope * meanX);
    }
}

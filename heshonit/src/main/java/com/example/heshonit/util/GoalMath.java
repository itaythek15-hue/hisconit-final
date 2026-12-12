package com.example.heshonit.util;

/** אלגוריתם 3: התקדמות יעד. */
public final class GoalMath {
    private GoalMath() {}

    /** אחוז ההתקדמות, מוגבל ל-100. */
    public static int percent(long saved, long target) {
        if (target <= 0) return 0;
        return (int) Math.min(100, saved * 100 / target);
    }
}

package com.example.heshonit.util;

import android.graphics.Color;

/** הקטגוריות הקבועות של האפליקציה. */
public final class Categories {
    public static final String[] EXPENSE = {"מזון", "בילויים", "בגדים", "אחר"};
    public static final String[] INCOME = {"משכורת", "מתנה", "עבודה נוספת", "אחר"};

    private Categories() {}
    public static int color(String category) {
        switch (category) {
            case "מזון": return Color.parseColor("#F59E0B");
            case "בילויים": return Color.parseColor("#8B5CF6");
            case "בגדים": return Color.parseColor("#EC4899");
            default: return Color.parseColor("#64748B");
        }
    }
}

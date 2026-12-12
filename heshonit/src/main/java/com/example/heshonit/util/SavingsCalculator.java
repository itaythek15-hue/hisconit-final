package com.example.heshonit.util;

/**
 * אלגוריתם 1: חישוב חיסכון חודשי.
 * חיסכון = הכנסות פחות הוצאות. אם הוא שלילי, לא מוסיפים אותו ליעד.
 * כל הסכומים באגורות.
 */
public final class SavingsCalculator {

    public static final class Result {
        public final long netSavings;
        public final boolean addToGoal;
        public final String warning; // null אם אין חריגה

        Result(long netSavings, boolean addToGoal, String warning) {
            this.netSavings = netSavings;
            this.addToGoal = addToGoal;
            this.warning = warning;
        }
    }

    private SavingsCalculator() {}

    public static Result calculate(long totalIncome, long totalExpenses) {
        long net = totalIncome - totalExpenses;
        if (net < 0) {
            String warning = "הוצאת החודש " + MoneyFormat.format(-net) + " יותר ממה שהרווחת";
            return new Result(net, false, warning);
        }
        return new Result(net, true, null);
    }
}

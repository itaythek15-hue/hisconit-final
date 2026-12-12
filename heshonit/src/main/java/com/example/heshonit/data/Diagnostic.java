package com.example.heshonit.data;

import com.example.heshonit.util.SavingsCalculator;

import java.util.List;

/** אבחון (סעיף 3.4): מחזיקה את כל ההכנסות וההוצאות ומבצעת את החישובים. */
public class Diagnostic {
    public final List<Income> incomes;
    public final List<Outcome> outcomes;

    public Diagnostic(List<Income> incomes, List<Outcome> outcomes) {
        this.incomes = incomes;
        this.outcomes = outcomes;
    }

    public long totalIncome() { return sum(incomes); }

    public long totalExpenses() { return sum(outcomes); }

    /** אלגוריתם 1: חיסכון, חריגה והאם להוסיף ליעד. */
    public SavingsCalculator.Result savings() {
        return SavingsCalculator.calculate(totalIncome(), totalExpenses());
    }

    private static long sum(List<? extends Money> list) {
        long total = 0;
        for (Money m : list) total += m.amount;
        return total;
    }
}

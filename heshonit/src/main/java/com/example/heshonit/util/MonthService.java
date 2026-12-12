package com.example.heshonit.util;

import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.Diagnostic;
import com.example.heshonit.data.MonthSummaryEntity;

import java.util.Set;
import java.util.TreeSet;

/** חייב לרוץ ברקע, לא על ה) מחשב ושומר סיכומי חודשים-UI). */
public final class MonthService {
    private MonthService() {}

    public static MonthSummaryEntity recompute(AppDatabase db, String uid, String month) {
        String from = Dates.monthStart(month);
        String to = Dates.monthEnd(month);
        Diagnostic d = new Diagnostic(db.incomeDao().inRange(uid, from, to),
                db.outcomeDao().inRange(uid, from, to, null));
        long income = d.totalIncome();
        long expenses = d.totalExpenses();
        SavingsCalculator.Result r = d.savings();

        MonthSummaryEntity s = new MonthSummaryEntity();
        s.uid = uid;
        s.month = month;
        s.totalIncome = income;
        s.totalExpenses = expenses;
        s.netSavings = r.netSavings;
        s.addToGoal = r.addToGoal;
        db.ensureUser(uid);
        db.monthSummaryDao().upsert(s);
        return s;
    }

    /** מחשב מחדש את כל החודשים שיש בהם פעולות, ואת החודש הנוכחי. */
    public static void recomputeAll(AppDatabase db, String uid) {
        Set<String> months = new TreeSet<>();
        months.addAll(db.incomeDao().months(uid));
        months.addAll(db.outcomeDao().months(uid));
        months.add(Dates.currentMonth());
        for (String m : months) recompute(db, uid, m);
    }
}

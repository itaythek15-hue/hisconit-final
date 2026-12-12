package com.example.heshonit;

import android.os.Bundle;
import android.widget.TextView;

import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.GoalEntity;
import com.example.heshonit.data.MonthSummaryEntity;
import com.example.heshonit.util.Dates;
import com.example.heshonit.util.Forecast;
import com.example.heshonit.util.MonthService;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.MoneyFormat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;
import java.util.Locale;

/**
 * מתי נגיע ליעד (לפי ממוצע החיסכון), ותחזית הוצאות לחודש הבא
 * בעזרת רגרסיה לינארית שנלמדת מהחודשים הקודמים (Forecast).
 */
public class BudgetActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);
        wireBack();
        findViewById(R.id.btnRecalc).setOnClickListener(v -> calc());
        calc();
        forecast();
    }

    private void forecast() {
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            MonthService.recomputeAll(db, uid);
            List<Integer> x = new ArrayList<>();
            List<Long> y = new ArrayList<>();
            String current = Dates.currentMonth();
            for (MonthSummaryEntity m : db.monthSummaryDao().all(uid)) {
                if (m.month.equals(current)) continue; // חודש שלא נגמר מטה את התחזית
                x.add(Forecast.monthIndex(m.month));
                y.add(m.totalExpenses);
            }
            Forecast.Model model = Forecast.fit(x, y);
            String text = model == null
                    ? "צריך לפחות 2 חודשים קודמים עם נתונים"
                    : MoneyFormat.format(model.predict(Forecast.monthIndex(current) + 1))
                            + " (לפי " + x.size() + " חודשים)";
            Async.ui(() -> ((TextView) findViewById(R.id.tvForecast)).setText(text));
        });
    }

    private void calc() {
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            GoalEntity g = db.goalDao().get(uid);
            if (g == null) {
                Async.ui(() -> ((TextView) findViewById(R.id.tvEtaGoal)).setText("עוד לא הגדרת יעד"));
                return;
            }
            long saved = g.initialAmount + db.monthSummaryDao().savedSinceGoal(uid);
            long remaining = Math.max(0, g.targetAmount - saved);
            double avg = db.monthSummaryDao().averagePositiveSavings(uid);

            String eta, date = "", months = "—";
            if (remaining == 0) {
                eta = "כבר הגעת ליעד!";
            } else if (avg <= 0) {
                eta = "אין עדיין חיסכון חיובי";
            } else {
                int m = (int) Math.ceil(remaining / avg);
                eta = m + " חודשים";
                months = m + " חודשים";
                Calendar c = Calendar.getInstance();
                c.add(Calendar.MONTH, m);
                date = "בערך ב-" + new SimpleDateFormat("MM/yyyy", Locale.US).format(c.getTime());
            }
            String etaF = eta, dateF = date, monthsF = months;
            Async.ui(() -> {
                ((TextView) findViewById(R.id.tvEtaGoal)).setText("היעד: " + g.name);
                ((TextView) findViewById(R.id.tvEta)).setText(etaF);
                ((TextView) findViewById(R.id.tvEtaDate)).setText(dateF);
                ((TextView) findViewById(R.id.tvRemaining)).setText(MoneyFormat.format(remaining));
                ((TextView) findViewById(R.id.tvAvg)).setText(avg <= 0 ? "—" : MoneyFormat.format(Math.round(avg)));
                ((TextView) findViewById(R.id.tvMonths)).setText(monthsF);
            });
        });
    }
}

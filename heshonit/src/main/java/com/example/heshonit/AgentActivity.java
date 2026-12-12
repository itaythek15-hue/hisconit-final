package com.example.heshonit;

import android.os.Bundle;
import android.widget.TextView;

import com.google.android.material.chip.ChipGroup;
import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.CategoryTotal;
import com.example.heshonit.data.GoalEntity;
import com.example.heshonit.util.AdviceClient;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.Dates;
import com.example.heshonit.util.MoneyFormat;

import java.util.List;

/** סעיף 6: סוכן AI. מראה את ההקשר שנשלח ומקבל תשובה דרך השרת. */
public class AgentActivity extends BaseActivity {
    private static final String[] QUESTIONS = {
            "איפה כדאי לי לקצץ בהוצאות?",
            "כמה אפשר לחרוג בבילויים החודש?",
            "תבנה לי תוכנית חיסכון ליעד שלי"};

    private ChipGroup chips;
    private TextView tvAnswer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agent);
        wireBack();
        chips = findViewById(R.id.chipQuestions);
        tvAnswer = findViewById(R.id.tvAnswer);
        prepareChips(chips, 0);
        loadContext();
        findViewById(R.id.btnAsk).setOnClickListener(v -> ask());
    }

    private void loadContext() {
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            String m = Dates.currentMonth();
            long inc = db.incomeDao().sumInRange(uid, Dates.monthStart(m), Dates.monthEnd(m));
            long exp = db.outcomeDao().sumInRange(uid, Dates.monthStart(m), Dates.monthEnd(m));
            List<CategoryTotal> cats = db.outcomeDao().categoryTotals(uid, Dates.monthStart(m), Dates.monthEnd(m));
            GoalEntity g = db.goalDao().get(uid);
            Async.ui(() -> {
                ((TextView) findViewById(R.id.tvAgentIncome)).setText(MoneyFormat.format(inc));
                ((TextView) findViewById(R.id.tvAgentExpenses)).setText(MoneyFormat.format(exp));
                ((TextView) findViewById(R.id.tvAgentTop)).setText(cats.isEmpty() ? "—" : cats.get(0).category);
                ((TextView) findViewById(R.id.tvAgentGoal)).setText(g == null ? "אין יעד" : g.name);
            });
        });
    }

    private void ask() {
        String question = QUESTIONS[selectedIndex(chips)];
        tvAnswer.setText("חושב...");
        String uid = uid();
        Async.io(() -> {
            String answer = AdviceClient.ask(AppDatabase.get(this), uid, question);
            Async.ui(() -> tvAnswer.setText(answer));
        });
    }
}

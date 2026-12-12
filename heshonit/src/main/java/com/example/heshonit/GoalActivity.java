package com.example.heshonit;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.GoalEntity;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.Dates;
import com.example.heshonit.util.GoalMath;
import com.example.heshonit.util.MonthService;
import com.example.heshonit.util.MoneyFormat;
import com.example.heshonit.util.SyncManager;

/** (הגדרת יעד חיסכון והצגת ההתקדמות אליו (אלגוריתם 3. */
public class GoalActivity extends BaseActivity {
    private EditText etName, etAmount, etSaved, etTargetDate;
    private TextView tvLabel;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal);
        wireBack();
        etName = findViewById(R.id.etGoalName);
        etAmount = findViewById(R.id.etGoalAmount);
        etSaved = findViewById(R.id.etSaved);
        etTargetDate = findViewById(R.id.etTargetDate);
        tvLabel = findViewById(R.id.tvProgressLabel);
        progress = findViewById(R.id.progressGoal);
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        load();
    }

    private void load() {
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            GoalEntity g = db.goalDao().get(uid);
            if (g == null) return;
            long saved = g.initialAmount + db.monthSummaryDao().savedSinceGoal(uid);
            int pct = GoalMath.percent(saved, g.targetAmount);
            Async.ui(() -> {
                etName.setText(g.name);
                etAmount.setText(String.valueOf(g.targetAmount / 100.0));
                etSaved.setText(String.valueOf(g.initialAmount / 100.0));
                etTargetDate.setText(g.targetDate == null ? "" : g.targetDate);
                tvLabel.setText("התקדמות: " + pct + "% (" + MoneyFormat.format(saved) + ")");
                progress.setProgress(pct);
            });
        });
    }

    private void save() {
        String name = etName.getText().toString().trim();
        long target = MoneyFormat.parseToAgorot(etAmount.getText().toString());
        long initial = etSaved.getText().toString().trim().isEmpty() ? 0 : MoneyFormat.parseToAgorot(etSaved.getText().toString());
        String targetDate = etTargetDate.getText().toString().trim();
        if (name.isEmpty()) { etName.setError("חסר שם"); return; }
        if (target <= 0) { etAmount.setError("סכום לא תקין"); return; }
        if (initial < 0) { etSaved.setError("סכום לא תקין"); return; }
        if (!targetDate.isEmpty() && Dates.endOfDayMillis(targetDate) < 0) {
            etTargetDate.setError("פורמט: yyyy-MM-dd");
            return;
        }
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            GoalEntity old = db.goalDao().get(uid);
            GoalEntity g = new GoalEntity();
            g.uid = uid;
            g.name = name;
            g.targetAmount = target;
            g.initialAmount = initial;
            g.createdDate = old == null ? Dates.today() : old.createdDate;
            g.targetDate = targetDate.isEmpty() ? null : targetDate;
            g.synced = false;
            db.ensureUser(uid);
            db.goalDao().upsert(g);
            MonthService.recomputeAll(db, uid);
            try { SyncManager.pushAll(db, uid); } catch (Exception ignored) { }
            boolean reached = GoalMath.percent(g.initialAmount + db.monthSummaryDao().savedSinceGoal(uid), g.targetAmount) >= 100;
            Async.ui(() -> {
                toast(reached ? "כל הכבוד! הגעת ליעד 🎉" : "היעד נשמר");
                finish();
            });
        });
    }
}

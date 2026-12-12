package com.example.heshonit;

import com.example.heshonit.util.Auth;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.GoalEntity;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.GoalMath;
import com.example.heshonit.util.MoneyFormat;

public class HomeActivity extends BaseActivity {
    private TextView tvGoalTitle;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (uid() == null) {
            startActivity(new Intent(this, SplashActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_home);
        tvGoalTitle = findViewById(R.id.tvGoalTitle);
        progress = findViewById(R.id.progressGoal);

        String name = Auth.displayName();
        ((TextView) findViewById(R.id.tvGreeting)).setText(name.isEmpty() ? "שלום" : "שלום, " + name);

        go(R.id.btnTransactions, TransactionActivity.class);
        go(R.id.btnSummary, SummaryActivity.class);
        go(R.id.btnChat, ChatActivity.class);
        go(R.id.btnGoal, GoalActivity.class);
        go(R.id.btnRequirements, RequirementsActivity.class);
        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (uid() == null) return;
        refreshGoal();
    }

    private void go(int buttonId, Class<?> target) {
        findViewById(buttonId).setOnClickListener(v -> startActivity(new Intent(this, target)));
    }

    private void logout() {
        Auth.logout();
        Intent i = new Intent(this, SplashActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }

    private void refreshGoal() {
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            GoalEntity g = db.goalDao().get(uid);
            long saved = g == null ? 0 : g.initialAmount + db.monthSummaryDao().savedSinceGoal(uid);
            Async.ui(() -> {
                if (g == null) {
                    tvGoalTitle.setText("עוד לא הגדרת יעד חיסכון");
                    progress.setProgress(0);
                } else {
                    int pct = GoalMath.percent(saved, g.targetAmount);
                    tvGoalTitle.setText(g.name + " · " + MoneyFormat.format(saved) + " מתוך " + MoneyFormat.format(g.targetAmount));
                    progress.setProgress(pct);
                }
            });
        });
    }
}

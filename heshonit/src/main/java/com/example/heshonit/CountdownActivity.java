package com.example.heshonit;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.GoalEntity;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.Dates;
import com.example.heshonit.util.GoalMath;
import com.example.heshonit.util.MoneyFormat;

import java.util.Locale;

/** סעיף 10: CountDownTimer עד תאריך היעד. */
public class CountdownActivity extends BaseActivity {
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_countdown);
        wireBack();
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            GoalEntity g = db.goalDao().get(uid);
            long saved = g == null ? 0 : g.initialAmount + db.monthSummaryDao().savedSinceGoal(uid);
            Async.ui(() -> start(g, saved));
        });
    }

    private void start(GoalEntity g, long saved) {
        TextView tvGoal = findViewById(R.id.tvCdGoal);
        TextView tvTimer = findViewById(R.id.tvTimer);
        if (g == null) { tvGoal.setText("עוד לא הגדרת יעד"); return; }
        tvGoal.setText(g.name);
        int pct = GoalMath.percent(saved, g.targetAmount);
        ((TextView) findViewById(R.id.tvProgress)).setText(pct + "% (" + MoneyFormat.format(saved) + " מתוך " + MoneyFormat.format(g.targetAmount) + ")");
        ((LinearProgressIndicator) findViewById(R.id.progressCd)).setProgress(pct);

        long end = g.targetDate == null ? -1 : Dates.endOfDayMillis(g.targetDate);
        if (end < 0) { tvTimer.setText("אין תאריך יעד"); return; }
        long left = end - System.currentTimeMillis();
        if (left <= 0) { tvTimer.setText("00:00:00:00"); return; }

        timer = new CountDownTimer(left, 1000) {
            @Override
            public void onTick(long ms) {
                long s = ms / 1000;
                tvTimer.setText(String.format(Locale.US, "%02d:%02d:%02d:%02d",
                        s / 86400, (s % 86400) / 3600, (s % 3600) / 60, s % 60));
            }

            @Override
            public void onFinish() { tvTimer.setText("00:00:00:00"); }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}

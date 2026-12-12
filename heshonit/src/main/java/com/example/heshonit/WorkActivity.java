package com.example.heshonit;

import android.content.Context;
import android.os.Bundle;
import android.widget.TextView;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.example.heshonit.util.MonthlySummaryWorker;

import java.util.concurrent.TimeUnit;

/** סעיף 6: WorkManager. אפשר להריץ ידנית או לבטל את התזמון. */
public class WorkActivity extends BaseActivity {
    private TextView tvState, tvLast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work);
        wireBack();
        tvState = findViewById(R.id.tvWorkState);
        tvLast = findViewById(R.id.tvLastRun);
        WorkManager wm = WorkManager.getInstance(this);
        findViewById(R.id.btnRunNow).setOnClickListener(v -> {
            OneTimeWorkRequest r = new OneTimeWorkRequest.Builder(MonthlySummaryWorker.class).build();
            wm.enqueue(r);
            wm.getWorkInfoByIdLiveData(r.getId()).observe(this, info -> {
                if (info == null) return;
                tvState.setText(info.getState() == WorkInfo.State.SUCCEEDED ? "הושלם" : info.getState().name());
                showLast();
            });
        });
        findViewById(R.id.btnCancel).setOnClickListener(v -> {
            wm.cancelUniqueWork(MonthlySummaryWorker.UNIQUE_NAME);
            tvState.setText("התזמון בוטל");
        });
        // מאפשר להפעיל מחדש אחרי ביטול
        tvState.setOnClickListener(v -> {
            wm.enqueueUniquePeriodicWork(MonthlySummaryWorker.UNIQUE_NAME, ExistingPeriodicWorkPolicy.KEEP,
                    new PeriodicWorkRequest.Builder(MonthlySummaryWorker.class, 30, TimeUnit.DAYS).build());
            tvState.setText("מתוזמן");
        });
        showLast();
    }

    private void showLast() {
        String last = getSharedPreferences("work", Context.MODE_PRIVATE).getString("lastRun", "—");
        tvLast.setText(last);
    }
}

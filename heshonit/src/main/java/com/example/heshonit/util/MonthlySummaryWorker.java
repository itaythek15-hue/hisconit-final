package com.example.heshonit.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.heshonit.data.AppDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** WorkManager: מחשב את סיכומי החודשים ברקע, גם כשהאפליקציה סגורה. */
public class MonthlySummaryWorker extends Worker {
    public static final String UNIQUE_NAME = "monthly_summary";

    public MonthlySummaryWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        String uid = Auth.uid();
        if (uid == null) return Result.success();
        MonthService.recomputeAll(AppDatabase.get(getApplicationContext()), uid);

        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        SharedPreferences p = getApplicationContext().getSharedPreferences("work", Context.MODE_PRIVATE);
        p.edit().putString("lastRun", now).apply();
        return Result.success();
    }
}

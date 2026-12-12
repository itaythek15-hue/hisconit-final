package com.example.heshonit;

import com.example.heshonit.util.Auth;
import android.app.Application;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.heshonit.util.AlarmScheduler;
import com.example.heshonit.util.MonthlySummaryWorker;
import com.example.heshonit.util.NotificationHelper;

import java.util.concurrent.TimeUnit;

public class HisconitApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Auth.init(this);
        NotificationHelper.createChannel(this);
        AlarmScheduler.scheduleFromPrefs(this);

        PeriodicWorkRequest req = new PeriodicWorkRequest.Builder(
                MonthlySummaryWorker.class, 30, TimeUnit.DAYS).build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                MonthlySummaryWorker.UNIQUE_NAME, ExistingPeriodicWorkPolicy.KEEP, req);
    }
}

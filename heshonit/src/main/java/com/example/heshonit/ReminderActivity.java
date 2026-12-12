package com.example.heshonit;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;
import android.widget.TimePicker;

import com.google.android.material.materialswitch.MaterialSwitch;
import androidx.core.app.ActivityCompat;

import com.example.heshonit.util.AlarmScheduler;
import com.example.heshonit.util.NotificationHelper;

/** סעיף 9: AlarmManager והתראה יומית. */
public class ReminderActivity extends BaseActivity {
    private MaterialSwitch sw;
    private TimePicker picker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);
        wireBack();
        sw = findViewById(R.id.swReminder);
        picker = findViewById(R.id.timePicker);
        picker.setIs24HourView(true);
        picker.setHour(AlarmScheduler.hour(this));
        picker.setMinute(AlarmScheduler.minute(this));
        sw.setChecked(AlarmScheduler.isEnabled(this));

        if (Build.VERSION.SDK_INT >= 33) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        findViewById(R.id.btnSaveReminder).setOnClickListener(v -> {
            AlarmScheduler.save(this, sw.isChecked(), picker.getHour(), picker.getMinute());
            AlarmScheduler.scheduleFromPrefs(this);
            toast(sw.isChecked() ? "התזכורת נקבעה" : "התזכורת כבויה");
        });
        findViewById(R.id.btnTestNotification).setOnClickListener(v ->
                NotificationHelper.show(this, "חסכונית", "זו התראת בדיקה"));
    }
}

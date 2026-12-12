package com.example.heshonit.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** מקבל את ה-Alarm, מציג התראה ומתזמן את התזכורת של מחר. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationHelper.show(context, "חסכונית", "הזנת היום את ההוצאות שלך?");
        AlarmScheduler.scheduleFromPrefs(context);
    }
}

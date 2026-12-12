package com.example.heshonit;

import android.content.Context;
import android.os.Bundle;
import android.widget.TextView;

import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.SyncManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** סעיף 7: סנכרון Room ו-Firestore. */
public class SyncActivity extends BaseActivity {
    private TextView tvState, tvLast, tvPending, tvLocal, tvCloud;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sync);
        wireBack();
        tvState = findViewById(R.id.tvSyncState);
        tvLast = findViewById(R.id.tvLastSync);
        tvPending = findViewById(R.id.tvPending);
        tvLocal = findViewById(R.id.tvLocalCount);
        tvCloud = findViewById(R.id.tvCloudCount);
        tvLast.setText(getSharedPreferences("sync", Context.MODE_PRIVATE).getString("last", "—"));
        findViewById(R.id.btnSync).setOnClickListener(v -> sync());
        refresh();
    }

    private void refresh() {
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            int local = db.incomeDao().count(uid) + db.outcomeDao().count(uid);
            int pending = SyncManager.pending(db, uid);
            Async.ui(() -> {
                tvLocal.setText(String.valueOf(local));
                tvPending.setText(String.valueOf(pending));
            });
        });
    }

    private void sync() {
        tvState.setText("מסנכרן...");
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            try {
                int sent = SyncManager.pushAll(db, uid);
                int cloud = SyncManager.cloudCount(uid);
                String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
                getSharedPreferences("sync", Context.MODE_PRIVATE).edit().putString("last", now).apply();
                Async.ui(() -> {
                    tvState.setText("נשלחו " + sent + " רשומות");
                    tvLast.setText(now);
                    tvCloud.setText(String.valueOf(cloud));
                    refresh();
                });
            } catch (Exception e) {
                Async.ui(() -> tvState.setText("נכשל: " + e.getMessage()));
            }
        });
    }
}

package com.example.heshonit;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import com.example.heshonit.util.Async;
import com.example.heshonit.util.ServerClient;

/** סעיף 9: חיבור לשרת. בודק /health ומודד זמן תגובה. */
public class ServerActivity extends BaseActivity {
    private EditText etUrl;
    private TextView tvStatus, tvLatency, tvResponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_server);
        wireBack();
        etUrl = findViewById(R.id.etServerUrl);
        tvStatus = findViewById(R.id.tvStatus);
        tvLatency = findViewById(R.id.tvLatency);
        tvResponse = findViewById(R.id.tvResponse);
        etUrl.setText(ServerClient.baseUrl);
        findViewById(R.id.btnCheck).setOnClickListener(v -> check());
    }
    private void check() {
        ServerClient.baseUrl = etUrl.getText().toString().trim();
        tvStatus.setText("בודק...");
        Async.io(() -> {
            long t0 = System.currentTimeMillis();
            try {
                String resp = ServerClient.get("/health");
                long ms = System.currentTimeMillis() - t0;
                Async.ui(() -> {
                    tvStatus.setText("מחובר");
                    tvLatency.setText(ms + " ms");
                    tvResponse.setText(resp);
                });
            } catch (Exception e) {
                Async.ui(() -> {
                    tvStatus.setText("לא מחובר");
                    tvLatency.setText("—");
                    tvResponse.setText(String.valueOf(e.getMessage()));
                });
            }
        });
    }
}

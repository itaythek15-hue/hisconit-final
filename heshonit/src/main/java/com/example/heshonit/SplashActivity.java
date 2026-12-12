package com.example.heshonit;

import com.example.heshonit.util.Auth;
import android.content.Intent;
import android.os.Bundle;


/** מסך פתיחה: אם המשתמש כבר מחובר ומאומת, עוברים ישר לבית. */
public class SplashActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Auth.uid() != null) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_splash);
        findViewById(R.id.btnStart).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.btnHaveAccount).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
    }
}

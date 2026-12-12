package com.example.heshonit;

import com.example.heshonit.util.Auth;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;


public class LoginActivity extends BaseActivity {
    private EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        wireBack();
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        String prefill = getIntent().getStringExtra("email");
        if (prefill != null) etEmail.setText(prefill);

        findViewById(R.id.btnLogin).setOnClickListener(v -> login());
        findViewById(R.id.tvForgot).setOnClickListener(v -> resetPassword());
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        if (email.isEmpty() || pass.isEmpty()) { toast("נא למלא אימייל וסיסמה"); return; }
        Auth.login(email, pass, error -> {
            if (error != null) { toast(error); return; }
            Intent i = new Intent(this, HomeActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    private void resetPassword() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) { etEmail.setError("הכנס אימייל כדי לאפס סיסמה"); return; }
        Auth.resetPassword(email, error -> toast(error == null ? "נשלח מייל לאיפוס סיסמה" : error));
    }
}

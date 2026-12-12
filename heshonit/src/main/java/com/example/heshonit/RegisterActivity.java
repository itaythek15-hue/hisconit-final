package com.example.heshonit;

import com.example.heshonit.util.Auth;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;



/** הרשמה (Firebase, או חשבון מקומי כשהוא לא מוגדר). */
public class RegisterActivity extends BaseActivity {
    private EditText etFullName, etEmail, etPassword, etConfirm;
    private CheckBox cbTerms;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        wireBack();
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        cbTerms = findViewById(R.id.cbTerms);
        btnRegister = findViewById(R.id.btnRegister);

        cbTerms.setOnCheckedChangeListener((b, checked) -> btnRegister.setEnabled(checked));
        btnRegister.setOnClickListener(v -> register());
    }

    private void register() {
        String name = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (name.isEmpty()) { etFullName.setError("חסר שם"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.setError("אימייל לא תקין"); return; }
        if (pass.length() < 6) { etPassword.setError("לפחות 6 תווים"); return; }
        if (!pass.equals(confirm)) { etConfirm.setError("הסיסמאות לא זהות"); return; }

        btnRegister.setEnabled(false);
        Auth.register(name, email, pass, error -> {
            btnRegister.setEnabled(true);
            if (error != null) { toast("ההרשמה נכשלה: " + error); return; }
            toast(Auth.isCloud() ? "נשלח קישור אימות למייל. עכשיו אפשר להתחבר" : "נרשמת. עכשיו אפשר להתחבר");
            startActivity(new Intent(this, LoginActivity.class).putExtra("email", email));
            finish();
        });
    }
}

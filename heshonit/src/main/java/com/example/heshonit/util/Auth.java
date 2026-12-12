package com.example.heshonit.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * הרשמה והתחברות. כשיש google-services.json עובדים מול Firebase,
 * ובלעדיו נשמר חשבון מקומי בטלפון (הסיסמה נשמרת כ-hash בלבד).
 */
public final class Auth {
    public interface Callback {
        /** error הוא null כשהפעולה הצליחה. */
        void done(String error);
    }

    private static Context app;

    private Auth() {}

    public static void init(Context context) { app = context.getApplicationContext(); }

    public static boolean isCloud() { return !FirebaseApp.getApps(app).isEmpty(); }

    public static String uid() {
        if (isCloud()) {
            FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
            return u == null ? null : u.getUid();
        }
        String email = prefs().getString("current", null);
        return email == null ? null : prefs().getString("uid:" + email, null);
    }

    public static String displayName() {
        if (isCloud()) {
            FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
            return u == null || u.getDisplayName() == null ? "" : u.getDisplayName();
        }
        return prefs().getString("name:" + prefs().getString("current", ""), "");
    }

    /** אחרי הרשמה המשתמש לא מחובר, ועובר למסך ההתחברות. */
    public static void register(String name, String email, String password, Callback cb) {
        if (!isCloud()) {
            String key = email.toLowerCase(java.util.Locale.ROOT);
            if (prefs().contains("uid:" + key)) { cb.done("כבר קיים חשבון עם האימייל הזה"); return; }
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            prefs().edit()
                    .putString("uid:" + key, "local-" + UUID.randomUUID())
                    .putString("name:" + key, name)
                    .putString("salt:" + key, Base64.encodeToString(salt, Base64.NO_WRAP))
                    .putString("hash:" + key, hash(password, salt))
                    .apply();
            cb.done(null);
            return;
        }
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            FirebaseUser user = auth.getCurrentUser();
            if (!task.isSuccessful() || user == null) { cb.done(message(task)); return; }
            Map<String, Object> profile = new HashMap<>();
            profile.put("name", name);
            profile.put("email", email);
            Tasks.whenAllComplete(
                    user.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(name).build()),
                    user.sendEmailVerification(),
                    FirebaseFirestore.getInstance().collection("users").document(user.getUid()).set(profile)
            ).addOnCompleteListener(t -> {
                auth.signOut();
                cb.done(null);
            });
        });
    }

    public static void login(String email, String password, Callback cb) {
        if (!isCloud()) {
            String key = email.toLowerCase(java.util.Locale.ROOT);
            String salt = prefs().getString("salt:" + key, null);
            boolean ok = salt != null && hash(password, Base64.decode(salt, Base64.NO_WRAP))
                    .equals(prefs().getString("hash:" + key, null));
            if (ok) prefs().edit().putString("current", key).apply();
            cb.done(ok ? null : "אימייל או סיסמה שגויים");
            return;
        }
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(t -> {
            FirebaseUser u = auth.getCurrentUser();
            if (!t.isSuccessful() || u == null) { cb.done("אימייל או סיסמה שגויים"); return; }
            if (u.isEmailVerified()) { cb.done(null); return; }
            u.sendEmailVerification().addOnCompleteListener(sent -> {
                auth.signOut();
                cb.done(sent.isSuccessful()
                        ? "צריך לאמת את המייל. שלחנו שוב קישור (בדוק גם בספאם)"
                        : "צריך לאמת את המייל דרך הקישור שנשלח אליך");
            });
        });
    }

    public static void logout() {
        if (isCloud()) FirebaseAuth.getInstance().signOut();
        else prefs().edit().remove("current").apply();
    }

    public static void resetPassword(String email, Callback cb) {
        if (!isCloud()) { cb.done("איפוס סיסמה יעבוד אחרי חיבור Firebase"); return; }
        FirebaseAuth.getInstance().sendPasswordResetEmail(email).addOnCompleteListener(t ->
                cb.done(t.isSuccessful() ? null : "לא הצלחנו לשלוח מייל"));
    }

    private static String message(Task<?> task) {
        return task.getException() == null ? "" : task.getException().getMessage();
    }

    private static SharedPreferences prefs() {
        return app.getSharedPreferences("local_auth", Context.MODE_PRIVATE);
    }

    private static String hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 20000, 160);
            byte[] bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();
            return Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}

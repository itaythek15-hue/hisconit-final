package com.example.heshonit.util;

import com.example.heshonit.BuildConfig;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;

import java.util.concurrent.TimeUnit;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** לקוח HTTP פשוט לשרת שלנו. מפתח ה-AI נשמר רק בשרת, לעולם לא באפליקציה. */
public final class ServerClient {
    public static volatile String baseUrl = BuildConfig.SERVER_URL;

    private ServerClient() {}

    public static String get(String path) throws Exception {
        return request("GET", path, null);
    }

    public static String post(String path, String jsonBody) throws Exception {
        return request("POST", path, jsonBody);
    }

    private static String request(String method, String path, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(baseUrl + path).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(5000);
        c.setReadTimeout(45000);
        // בבקשות עם נתונים מצרפים טוקן זיהוי, והשרת בודק מי המשתמש
        if (body != null && Auth.isCloud() && FirebaseAuth.getInstance().getCurrentUser() != null) {
            String token = Tasks.await(FirebaseAuth.getInstance().getCurrentUser().getIdToken(false),
                    10, TimeUnit.SECONDS).getToken();
            c.setRequestProperty("Authorization", "Bearer " + token);
        }
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (OutputStream os = c.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }
        int code = c.getResponseCode();
        BufferedReader in = new BufferedReader(new InputStreamReader(
                code >= 400 ? c.getErrorStream() : c.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) sb.append(line);
        in.close();
        if (code >= 400) throw new Exception("HTTP " + code);
        return sb.toString();
    }
}

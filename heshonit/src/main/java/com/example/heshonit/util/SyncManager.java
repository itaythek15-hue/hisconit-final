package com.example.heshonit.util;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.GoalEntity;
import com.example.heshonit.data.MonthSummaryEntity;
import com.example.heshonit.data.Income;
import com.example.heshonit.data.Outcome;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * סנכרון בין Room (ל (מקומי-Firestore (ענן).
 * מבנה לפי סעיף 3.5: Income/{uid}, Outcome/{uid}, Goal/{uid}, Diagnostic/{uid}. חייב לרוץ ברקע (Tasks.await חוסם).
 */
public final class SyncManager {
    private SyncManager() {}

    private static void requireCloud() throws Exception {
        if (!Auth.isCloud()) throw new Exception("Firebase עוד לא מחובר");
    }

    /** מחזיר כמה רשומות נשלחו. זורק חריגה אם אין רשת. */
    public static int pushAll(AppDatabase db, String uid) throws Exception {
        requireCloud();
        FirebaseFirestore fs = FirebaseFirestore.getInstance();
        int sent = 0;

        for (Income e : db.incomeDao().unsynced(uid)) {
            Map<String, Object> m = new HashMap<>();
            m.put("amount", e.amount);
            m.put("description", e.description);
            m.put("source", e.source);
            m.put("date", e.date);
            Tasks.await(fs.collection("Income").document(uid).collection("dates")
                    .document(e.date + "_" + e.cloudId).set(m), 15, TimeUnit.SECONDS);
            db.incomeDao().markSynced(e.id);
            sent++;
        }
        for (Outcome e : db.outcomeDao().unsynced(uid)) {
            Map<String, Object> m = new HashMap<>();
            m.put("amount", e.amount);
            m.put("description", e.description);
            m.put("category", e.category);
            m.put("date", e.date);
            Tasks.await(fs.collection("Outcome").document(uid).collection("dates")
                    .document(e.date + "_" + e.cloudId).set(m), 15, TimeUnit.SECONDS);
            db.outcomeDao().markSynced(e.id);
            sent++;
        }
        GoalEntity g = db.goalDao().get(uid);
        if (g != null && !g.synced) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", g.name);
            m.put("targetAmount", g.targetAmount);
            m.put("initialAmount", g.initialAmount);
            m.put("createdDate", g.createdDate);
            m.put("targetDate", g.targetDate);
            Tasks.await(fs.collection("Goal").document(uid).set(m), 15, TimeUnit.SECONDS);
            db.goalDao().markSynced(uid);
            sent++;
        }
        pushDiagnostic(fs, db, uid);
        return sent;
    }

    /** Diagnostic/{uid}: החודש הנוכחי והחיסכון שנצבר, ו-PreviousMonths לפי חודש. */
    private static void pushDiagnostic(FirebaseFirestore fs, AppDatabase db, String uid) throws Exception {
        String current = Dates.currentMonth();
        Map<String, Object> root = new HashMap<>();
        root.put("monthlySavings", db.monthSummaryDao().savedSinceGoal(uid));
        for (MonthSummaryEntity s : db.monthSummaryDao().all(uid)) {
            Map<String, Object> m = new HashMap<>();
            m.put("month", s.month);
            m.put("totalIncome", s.totalIncome);
            m.put("totalExpenses", s.totalExpenses);
            m.put("netSavings", s.netSavings);
            if (s.month.equals(current)) {
                root.put("currentMonth", m);
            } else {
                Tasks.await(fs.collection("Diagnostic").document(uid).collection("PreviousMonths")
                        .document(s.month).set(m), 15, TimeUnit.SECONDS);
            }
        }
        Tasks.await(fs.collection("Diagnostic").document(uid).set(root), 15, TimeUnit.SECONDS);
    }

    public static int pending(AppDatabase db, String uid) {
        int n = db.incomeDao().unsynced(uid).size() + db.outcomeDao().unsynced(uid).size();
        GoalEntity g = db.goalDao().get(uid);
        if (g != null && !g.synced) n++;
        return n;
    }

    /** כמה הוצאות+הכנסות יש בענן. */
    public static int cloudCount(String uid) throws Exception {
        requireCloud();
        FirebaseFirestore fs = FirebaseFirestore.getInstance();
        int a = Tasks.await(fs.collection("Income").document(uid).collection("dates").get(), 15, TimeUnit.SECONDS).size();
        int b = Tasks.await(fs.collection("Outcome").document(uid).collection("dates").get(), 15, TimeUnit.SECONDS).size();
        return a + b;
    }
}

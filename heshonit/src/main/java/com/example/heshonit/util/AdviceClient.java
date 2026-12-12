package com.example.heshonit.util;

import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.CategoryTotal;
import com.example.heshonit.data.GoalEntity;
import com.example.heshonit.data.MonthSummaryEntity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/**
 * אלגוריתם 4: בניית ההקשר לסוכן ה-AI ושליחתו לשרת.
 * אם השרת לא זמין, מחזירים עצה פשוטה שמחושבת מקומית.
 */
public final class AdviceClient {
    private AdviceClient() {}

    /** חייב לרוץ ברקע. */
    public static String ask(AppDatabase db, String uid, String question) {
        String month = Dates.currentMonth();
        long income = db.incomeDao().sumInRange(uid, Dates.monthStart(month), Dates.monthEnd(month));
        long expenses = db.outcomeDao().sumInRange(uid, Dates.monthStart(month), Dates.monthEnd(month));
        List<CategoryTotal> cats = db.outcomeDao().categoryTotals(uid, Dates.monthStart(month), Dates.monthEnd(month));
        GoalEntity goal = db.goalDao().get(uid);
        try {
            JSONObject ctx = new JSONObject();
            ctx.put("income", income / 100.0);
            ctx.put("expenses", expenses / 100.0);
            JSONArray arr = new JSONArray();
            for (CategoryTotal t : cats) {
                arr.put(new JSONObject().put("category", t.category).put("total", t.total / 100.0));
            }
            ctx.put("categories", arr);
            if (goal != null) {
                ctx.put("goalName", goal.name);
                ctx.put("goalTarget", goal.targetAmount / 100.0);
                ctx.put("goalSaved", (goal.initialAmount + db.monthSummaryDao().savedSinceGoal(uid)) / 100.0);
            }
            JSONArray history = new JSONArray();
            for (MonthSummaryEntity s : db.monthSummaryDao().all(uid)) {
                history.put(new JSONObject().put("month", s.month)
                        .put("income", s.totalIncome / 100.0).put("expenses", s.totalExpenses / 100.0));
            }
            ctx.put("history", history);
            JSONObject body = new JSONObject().put("question", question).put("context", ctx);
            String resp = ServerClient.post("/advice", body.toString());
            return new JSONObject(resp).getString("answer");
        } catch (Exception e) {
            return localAdvice(income, expenses, cats);
        }
    }

    private static String localAdvice(long income, long expenses, List<CategoryTotal> cats) {
        StringBuilder sb = new StringBuilder("(השרת לא זמין, זו עצה בסיסית מהטלפון)\n");
        if (expenses > income) {
            sb.append("הוצאת החודש ").append(MoneyFormat.format(expenses - income)).append(" יותר ממה שהרווחת. ");
        } else {
            sb.append("נשארו לך ").append(MoneyFormat.format(income - expenses)).append(" החודש. ");
        }
        if (!cats.isEmpty()) {
            sb.append("הקטגוריה הגבוהה ביותר היא ").append(cats.get(0).category)
              .append(" (").append(MoneyFormat.format(cats.get(0).total)).append("). כדאי להתחיל לקצץ שם.");
        }
        return sb.toString();
    }
}

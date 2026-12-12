package com.example.heshonit;

import android.os.Bundle;
import android.widget.TextView;

import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.CategoryTotal;
import com.example.heshonit.data.GoalEntity;
import com.example.heshonit.data.UserWithData;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.Dates;
import com.example.heshonit.util.MoneyFormat;

import java.util.List;

/** סעיף 6: הדגמת GROUP BY ו-JOIN של Room על הנתונים האמיתיים. */
public class RoomQueryActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_query);
        wireBack();
        findViewById(R.id.btnRun).setOnClickListener(v -> run());
        run();
    }

    private void run() {
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            String m = Dates.currentMonth();
            List<CategoryTotal> cats = db.outcomeDao().categoryTotals(uid, Dates.monthStart(m), Dates.monthEnd(m));
            StringBuilder sb = new StringBuilder();
            for (CategoryTotal t : cats) {
                sb.append(t.category).append(": ").append(MoneyFormat.format(t.total)).append("\n");
            }
            if (cats.isEmpty()) sb.append("אין הוצאות החודש. הוסף הוצאה ונסה שוב.");

            GoalEntity g = db.goalDao().get(uid);
            long joined = db.monthSummaryDao().savedSinceGoal(uid);
            String join = g == null ? "אין יעד, ה-JOIN 0 מחזיר" : MoneyFormat.format(joined) + " נחסכו מאז שהוגדר היעד \"" + g.name+ "\"";
            UserWithData all = db.userDao().withData(uid);
            if (all != null) {
                join += "\n\n@Relation: למשתמש " + all.incomes.size() + " הכנסות, "
                        + all.outcomes.size() + " הוצאות" + (all.goal == null ? "" : " ויעד אחד");
            }
            String joinText = join;
            Async.ui(() -> {
                ((TextView) findViewById(R.id.tvGroupResult)).setText(sb.toString().trim());
                ((TextView) findViewById(R.id.tvJoinResult)).setText(joinText);
            });
        });
    }
}

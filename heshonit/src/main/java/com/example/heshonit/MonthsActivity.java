package com.example.heshonit;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.MonthSummaryEntity;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.Dates;
import com.example.heshonit.util.MonthService;
import com.example.heshonit.util.MoneyFormat;

import java.util.List;

/** רשימת חודשים קודמים. לחיצה על חודש פותחת את הסיכום שלו. */
public class MonthsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_months);
        wireBack();
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            MonthService.recomputeAll(db, uid);
            List<MonthSummaryEntity> all = db.monthSummaryDao().all(uid);
            Async.ui(() -> render(all));
        });
    }

    private void render(List<MonthSummaryEntity> all) {
        LinearLayout list = findViewById(R.id.monthsList);
        list.removeAllViews();
        String current = Dates.currentMonth();
        int shown = 0;
        for (MonthSummaryEntity s : all) {
            if (s.month.equals(current)) continue; // זה החודש הנוכחי, לא "קודם"
            View item = LayoutInflater.from(this).inflate(R.layout.item_month, list, false);
            ((TextView) item.findViewById(R.id.tvMonthTitle)).setText(Dates.monthLabel(s.month));
            ((TextView) item.findViewById(R.id.tvMonthSub)).setText(
                    "הכנסות " + MoneyFormat.format(s.totalIncome) + " · הוצאות " + MoneyFormat.format(s.totalExpenses)
                            + " · חיסכון " + MoneyFormat.format(s.netSavings));
            item.setOnClickListener(v -> {
                Intent i = new Intent(this, SummaryActivity.class);
                i.putExtra(SummaryActivity.EXTRA_MONTH, s.month);
                startActivity(i);
            });
            list.addView(item);
            shown++;
        }
        findViewById(R.id.tvEmpty).setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }
}

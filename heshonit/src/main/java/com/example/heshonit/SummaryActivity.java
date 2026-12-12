package com.example.heshonit;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.CategoryTotal;
import com.example.heshonit.data.Diagnostic;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.Categories;
import com.example.heshonit.util.CategoryPercent;
import com.example.heshonit.util.Dates;
import com.example.heshonit.util.MoneyFormat;
import com.example.heshonit.util.SavingsCalculator;

import java.util.ArrayList;
import java.util.List;

/** סיכום חודש עם תרשים עוגה. מקבל EXTRA_MONTH (yyyy-MM), ואם אין, החודש הנוכחי. */
public class SummaryActivity extends BaseActivity {
    public static final String EXTRA_MONTH = "month";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);
        wireBack();
        if (getIntent().hasExtra(EXTRA_MONTH)) {
            ((TextView) findViewById(R.id.btnBack)).setText("← חודשים");
        }
        String month = getIntent().getStringExtra(EXTRA_MONTH);
        if (month == null) month = Dates.currentMonth();
        final String m = month;
        ((TextView) findViewById(R.id.tvSummaryTitle)).setText("סיכום " + Dates.monthLabel(m));
        findViewById(R.id.btnPrevMonths).setOnClickListener(v ->
                startActivity(new Intent(this, MonthsActivity.class)));
        load(m);
    }

    private void load(String month) {
        String uid = uid();
        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            String from = Dates.monthStart(month), to = Dates.monthEnd(month);
            Diagnostic d = new Diagnostic(db.incomeDao().inRange(uid, from, to),
                    db.outcomeDao().inRange(uid, from, to, null));
            long income = d.totalIncome();
            long expenses = d.totalExpenses();
            List<CategoryTotal> cats = db.outcomeDao().categoryTotals(uid, from, to);
            SavingsCalculator.Result r = d.savings();
            int[] pct = CategoryPercent.compute(cats);
            Async.ui(() -> show(income, expenses, r, cats, pct));
        });
    }

    private void show(long income, long expenses, SavingsCalculator.Result r, List<CategoryTotal> cats, int[] pct) {
        ((TextView) findViewById(R.id.tvIncome)).setText(MoneyFormat.format(income));
        ((TextView) findViewById(R.id.tvExpenses)).setText(MoneyFormat.format(expenses));
        ((TextView) findViewById(R.id.tvLeft)).setText(MoneyFormat.format(r.netSavings));
        TextView warn = findViewById(R.id.tvWarning);
        if (r.warning != null) {
            warn.setText("⚠ " + r.warning);
            warn.setVisibility(android.view.View.VISIBLE);
        } else {
            warn.setVisibility(android.view.View.GONE);
        }

        PieChart chart = findViewById(R.id.pieChart);
        LinearLayout legend = findViewById(R.id.legend);
        legend.removeAllViews();
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (int i = 0; i < cats.size(); i++) {
            CategoryTotal t = cats.get(i);
            entries.add(new PieEntry(t.total / 100f, t.category));
            colors.add(Categories.color(t.category));
            TextView row = new TextView(this);
            row.setText("● " + t.category + "  " + String.format(java.util.Locale.US, "%.2f%%", pct[i] / 100.0) + "  (" + MoneyFormat.format(t.total) + ")");
            row.setTextColor(Categories.color(t.category));
            row.setTextSize(15);
            row.setPadding(0, 6, 0, 6);
            row.setGravity(Gravity.START);
            legend.addView(row);
        }
        if (entries.isEmpty()) {
            chart.clear();
            chart.setNoDataText("לא הוכנסו הוצאות בחודש הזה");
            return;
        }
        PieDataSet set = new PieDataSet(entries, "");
        set.setColors(colors);
        set.setValueTextColor(Color.WHITE);
        set.setValueTextSize(12f);
        chart.setData(new PieData(set));
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setDrawEntryLabels(false);
        chart.setHoleRadius(55f);
        chart.invalidate();
    }
}

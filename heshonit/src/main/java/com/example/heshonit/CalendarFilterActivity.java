package com.example.heshonit;

import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.chip.ChipGroup;
import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.Outcome;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.Dates;
import com.example.heshonit.util.MoneyFormat;

import java.util.List;

/** סעיף 10: לוח שנה עם סינון. בוחרים יום וקטגוריה ורואים את ההוצאות. */
public class CalendarFilterActivity extends BaseActivity {
    private static final String[] FILTERS = {null, "מזון", "בילויים", "בגדים", "אחר"};
    private String selectedDate = Dates.today();
    private ChipGroup chips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar_filter);
        wireBack();
        chips = findViewById(R.id.chipFilter);
        prepareChips(chips, 0);
        chips.setOnCheckedStateChangeListener((g, ids) -> load());
        CalendarView cv = findViewById(R.id.calendarView);
        cv.setOnDateChangeListener((view, y, m, d) -> {
            selectedDate = Dates.format(y, m, d);
            load();
        });
        load();
    }

    private void load() {
        String category = FILTERS[selectedIndex(chips)];
        String date = selectedDate;
        String uid = uid();
        Async.io(() -> {
            List<Outcome> list = AppDatabase.get(this).outcomeDao().inRange(uid, date, date, category);
            long total = 0;
            for (Outcome e : list) total += e.amount;
            long totalF = total;
            Async.ui(() -> {
                ((TextView) findViewById(R.id.tvDay)).setText(date + (category == null ? "" : " · " + category));
                ((TextView) findViewById(R.id.tvCount)).setText(list.size() + " הוצאות, סה\"כ " + MoneyFormat.format(totalF));
                LinearLayout box = findViewById(R.id.listContainer);
                box.removeAllViews();
                for (Outcome e : list) {
                    TextView t = new TextView(this);
                    t.setText(e.category + ": " + MoneyFormat.format(e.amount)
                            + (e.description == null || e.description.isEmpty() ? "" : " (" + e.description + ")"));
                    t.setPadding(0, 8, 0, 8);
                    box.addView(t);
                }
            });
        });
    }
}

package com.example.heshonit;

import android.os.Bundle;
import android.widget.EditText;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.example.heshonit.data.AppDatabase;
import com.example.heshonit.data.Income;
import com.example.heshonit.data.Outcome;
import com.example.heshonit.util.Async;
import com.example.heshonit.util.Categories;
import com.example.heshonit.util.Dates;
import com.example.heshonit.util.MonthService;
import com.example.heshonit.util.MoneyFormat;
import com.example.heshonit.util.SyncManager;

/** הוספת הוצאה או הכנסה. נשמר מיידית ב-Room ואז נשלח ל-Firestore. */
public class TransactionActivity extends BaseActivity {
    private MaterialButtonToggleGroup toggle;
    private ChipGroup chips;
    private EditText etDescription, etAmount;
    private boolean isExpense = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);
        wireBack();
        toggle = findViewById(R.id.toggleType);
        chips = findViewById(R.id.chipCategories);
        etDescription = findViewById(R.id.etDescription);
        etAmount = findViewById(R.id.etAmount);

        toggle.setSingleSelection(true);
        toggle.setSelectionRequired(true);
        toggle.check(R.id.btnTypeExpense);
        prepareChips(chips, 0);
        applyCategories(Categories.EXPENSE);

        toggle.addOnButtonCheckedListener((group, checkedId, checked) -> {
            if (!checked) return;
            isExpense = checkedId == R.id.btnTypeExpense;
            applyCategories(isExpense ? Categories.EXPENSE : Categories.INCOME);
        });
        findViewById(R.id.btnAdd).setOnClickListener(v -> save());
    }
    private void applyCategories(String[] names) {
        for (int i = 0; i < chips.getChildCount() && i < names.length; i++) {
            ((Chip) chips.getChildAt(i)).setText(names[i]);
        }
        ((Chip) chips.getChildAt(0)).setChecked(true);
    }

    private void save() {
        long amount = MoneyFormat.parseToAgorot(etAmount.getText().toString());
        if (amount <= 0) { etAmount.setError("סכום לא תקין"); return; }
        String desc = etDescription.getText().toString().trim();
        String category = (isExpense ? Categories.EXPENSE : Categories.INCOME)[selectedIndex(chips)];
        String uid = uid();
        String date = Dates.today();

        Async.io(() -> {
            AppDatabase db = AppDatabase.get(this);
            db.ensureUser(uid);
            if (isExpense) {
                Outcome e = new Outcome();
                e.uid = uid; e.amount = amount; e.description = desc; e.category = category; e.date = date;
                db.outcomeDao().insert(e);
            } else {
                Income e = new Income();
                e.uid = uid; e.amount = amount; e.description = desc; e.source = category; e.date = date;
                db.incomeDao().insert(e);
            }
            MonthService.recompute(db, uid, Dates.currentMonth());
            boolean cloud = true;
            try { SyncManager.pushAll(db, uid); } catch (Exception ex) { cloud = false; } // נסנכרן אחר כך
            boolean finalCloud = cloud;
            Async.ui(() -> {
                toast(finalCloud ? "נשמר" : "נשמר בטלפון, יסונכרן כשיהיה חיבור");
                etAmount.setText("");
                etDescription.setText("");
            });
        });
    }
}

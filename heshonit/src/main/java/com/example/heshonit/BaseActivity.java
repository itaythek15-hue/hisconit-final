package com.example.heshonit;

import com.example.heshonit.util.Auth;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

/** פונקציות משותפות לכל המסכים. */
public abstract class BaseActivity extends AppCompatActivity {

    /** מרחיק את התוכן משורת המצב, משורת הניווט ומהמקלדת. */
    @Override
    public void onContentChanged() {
        super.onContentChanged();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    /** ה-uid של המשתמש המחובר, או null. */
    protected String uid() {
        return Auth.uid();
    }

    protected void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    /** מחבר את כפתור "חזרה" שבראש המסך, אם יש. */
    protected void wireBack() {
        View b = findViewById(R.id.btnBack);
        if (b != null) b.setOnClickListener(v -> finish());
    }

    /** מכין ChipGroup שנבנה ב-XML: בחירה יחידה ו-id לכל צ'יפ. */
    protected void prepareChips(ChipGroup group, int defaultIndex) {
        group.setSingleSelection(true);
        group.setSelectionRequired(true);
        for (int i = 0; i < group.getChildCount(); i++) {
            Chip c = (Chip) group.getChildAt(i);
            if (c.getId() == View.NO_ID) c.setId(View.generateViewId());
            c.setCheckable(true);
        }
        if (group.getChildCount() > 0) {
            ((Chip) group.getChildAt(defaultIndex)).setChecked(true);
        }
    }

    protected int selectedIndex(ChipGroup group) {
        int id = group.getCheckedChipId();
        View v = group.findViewById(id);
        return v == null ? 0 : group.indexOfChild(v);
    }
}

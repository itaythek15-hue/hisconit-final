package com.example.heshonit;

import android.content.Intent;
import android.os.Bundle;

/** מסך מרכז: כפתור לכל דרישה מהקורס. */
public class RequirementsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_requirements);
        wireBack();
        open(R.id.btnRoom, RoomQueryActivity.class);
        open(R.id.btnWork, WorkActivity.class);
        open(R.id.btnAgent, AgentActivity.class);
        open(R.id.btnSync, SyncActivity.class);
        open(R.id.btnReminder, ReminderActivity.class);
        open(R.id.btnServer, ServerActivity.class);
        open(R.id.btnBudget, BudgetActivity.class);
        open(R.id.btnCalendar, CalendarFilterActivity.class);
        open(R.id.btnCountdown, CountdownActivity.class);
    }

    private void open(int id, Class<?> target) {
        findViewById(id).setOnClickListener(v -> startActivity(new Intent(this, target)));
    }
}

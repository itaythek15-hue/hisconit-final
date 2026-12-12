package com.example.heshonit.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** סיכום חודש. שמור כדי שחודשים קודמים לא יחושבו מחדש בכל פתיחה. */
@Entity(tableName = "month_summaries",
        indices = {@Index(value = {"uid", "month"}, unique = true)},
        foreignKeys = @ForeignKey(entity = User.class, parentColumns = "uid",
                childColumns = "uid", onDelete = ForeignKey.CASCADE))
public class MonthSummaryEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String uid;
    public String month;        // yyyy-MM
    public long totalIncome;
    public long totalExpenses;
    public long netSavings;     // יכול להיות שלילי
    public boolean addToGoal;   // true אם החיסכון חיובי או אפס
}

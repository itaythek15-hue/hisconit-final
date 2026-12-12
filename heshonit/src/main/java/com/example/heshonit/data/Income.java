package com.example.heshonit.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** הכנסה אחת. */
@Entity(tableName = "incomes", indices = {@Index("uid"), @Index("date")},
        foreignKeys = @ForeignKey(entity = User.class, parentColumns = "uid",
                childColumns = "uid", onDelete = ForeignKey.CASCADE))
public class Income extends Money {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String uid;
    public String source; // משכורת, מתנה, עבודה נוספת, אחר
    /** מזהה קבוע למסמך בענן, לא משתנה גם אם מסד הנתונים המקומי נבנה מחדש. */
    public String cloudId = java.util.UUID.randomUUID().toString();
    public boolean synced;  // האם כבר נשלחה ל-Firestore
}

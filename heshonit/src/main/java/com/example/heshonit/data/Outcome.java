package com.example.heshonit.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** הוצאה אחת. */
@Entity(tableName = "outcomes", indices = {@Index("uid"), @Index("date"), @Index("category")},
        foreignKeys = {
                @ForeignKey(entity = User.class, parentColumns = "uid",
                        childColumns = "uid", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Category.class, parentColumns = "name",
                        childColumns = "category")})
public class Outcome extends Money {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String uid;
    public String category; // מזון, בילויים, בגדים, אחר
    /** מזהה קבוע למסמך בענן, לא משתנה גם אם מסד הנתונים המקומי נבנה מחדש. */
    public String cloudId = java.util.UUID.randomUUID().toString();
    public boolean synced;  // האם כבר נשלחה ל-Firestore
}

package com.example.heshonit.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

/** יעד חיסכון פעיל אחד לכל משתמש. */
@Entity(tableName = "goals",
        foreignKeys = @ForeignKey(entity = User.class, parentColumns = "uid",
                childColumns = "uid", onDelete = ForeignKey.CASCADE))
public class GoalEntity {
    @PrimaryKey
    @NonNull
    public String uid = "";
    public String name;
    public long targetAmount;   // אגורות
    public long initialAmount;  // אגורות
    public String createdDate;  // yyyy-MM-dd
    public String targetDate;   // yyyy-MM-dd או null (לספירה לאחור)
    public boolean synced;
}

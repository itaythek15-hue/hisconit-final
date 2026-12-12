package com.example.heshonit.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** משתמש. ההורה של כל שאר הטבלאות (יחס אחד לרבים). */
@Entity(tableName = "users")
public class User {
    @PrimaryKey
    @NonNull
    public String uid = "";
}

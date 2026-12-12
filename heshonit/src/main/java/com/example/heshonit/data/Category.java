package com.example.heshonit.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** קטגוריית הוצאה. כל הוצאה מצביעה על קטגוריה אחת. */
@Entity(tableName = "categories")
public class Category {
    @PrimaryKey
    @NonNull
    public String name = "";
}

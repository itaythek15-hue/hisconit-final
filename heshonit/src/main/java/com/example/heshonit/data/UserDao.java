package com.example.heshonit.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

@Dao
public interface UserDao {
    /** IGNORE ולא REPLACE, כי החלפה הייתה מוחקת בשרשרת את כל נתוני המשתמש. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(User user);

    /** @Relation: המשתמש יחד עם כל ההכנסות, ההוצאות והיעד שלו. */
    @Transaction
    @Query("SELECT * FROM users WHERE uid = :uid")
    UserWithData withData(String uid);
}

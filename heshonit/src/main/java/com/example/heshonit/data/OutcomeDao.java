package com.example.heshonit.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface OutcomeDao {
    @Insert
    long insert(Outcome e);

    /** סינון לפי טווח תאריכים וקטגוריה. category = null מחזיר את כל הקטגוריות. */
    @Query("SELECT * FROM outcomes WHERE uid = :uid AND date BETWEEN :from AND :to "
            + "AND (:category IS NULL OR category = :category) ORDER BY date DESC, id DESC")
    List<Outcome> inRange(String uid, String from, String to, String category);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM outcomes WHERE uid = :uid AND date BETWEEN :from AND :to")
    long sumInRange(String uid, String from, String to);

    /** JOIN + GROUP BY: סכום ההוצאות בכל קטגוריה. מזין את תרשים העוגה. */
    @Query("SELECT c.name AS category, SUM(o.amount) AS total FROM outcomes o "
            + "INNER JOIN categories c ON c.name = o.category "
            + "WHERE o.uid = :uid AND o.date BETWEEN :from AND :to GROUP BY c.name ORDER BY total DESC")
    List<CategoryTotal> categoryTotals(String uid, String from, String to);

    @Query("SELECT * FROM outcomes WHERE uid = :uid AND synced = 0")
    List<Outcome> unsynced(String uid);

    @Query("UPDATE outcomes SET synced = 1 WHERE id = :id")
    void markSynced(long id);

    @Query("SELECT COUNT(*) FROM outcomes WHERE uid = :uid")
    int count(String uid);

    @Query("SELECT DISTINCT substr(date, 1, 7) FROM outcomes WHERE uid = :uid")
    List<String> months(String uid);
}

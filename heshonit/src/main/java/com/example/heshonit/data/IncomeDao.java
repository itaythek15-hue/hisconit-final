package com.example.heshonit.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface IncomeDao {
    @Insert
    long insert(Income e);

    @Query("SELECT * FROM incomes WHERE uid = :uid AND date BETWEEN :from AND :to ORDER BY date DESC, id DESC")
    List<Income> inRange(String uid, String from, String to);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM incomes WHERE uid = :uid AND date BETWEEN :from AND :to")
    long sumInRange(String uid, String from, String to);

    @Query("SELECT * FROM incomes WHERE uid = :uid AND synced = 0")
    List<Income> unsynced(String uid);

    @Query("UPDATE incomes SET synced = 1 WHERE id = :id")
    void markSynced(long id);

    @Query("SELECT COUNT(*) FROM incomes WHERE uid = :uid")
    int count(String uid);

    @Query("SELECT DISTINCT substr(date, 1, 7) FROM incomes WHERE uid = :uid")
    List<String> months(String uid);
}

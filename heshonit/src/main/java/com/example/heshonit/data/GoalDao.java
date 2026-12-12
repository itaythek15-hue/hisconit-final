package com.example.heshonit.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface GoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(GoalEntity goal);

    @Query("SELECT * FROM goals WHERE uid = :uid LIMIT 1")
    GoalEntity get(String uid);

    @Query("UPDATE goals SET synced = 1 WHERE uid = :uid")
    void markSynced(String uid);
}

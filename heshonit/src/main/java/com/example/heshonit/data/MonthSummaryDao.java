package com.example.heshonit.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MonthSummaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(MonthSummaryEntity s);

    @Query("SELECT * FROM month_summaries WHERE uid = :uid ORDER BY month DESC")
    List<MonthSummaryEntity> all(String uid);

    /**
     * JOIN: סך החיסכון החיובי מכל החודשים מאז הגדרת היעד.
     * מחבר את סיכומי החודשים ליעד של אותו משתמש.
     */
    @Query("SELECT COALESCE(SUM(s.netSavings), 0) FROM month_summaries s "
            + "INNER JOIN goals g ON s.uid = g.uid "
            + "WHERE s.uid = :uid AND s.addToGoal = 1 AND s.month >= substr(g.createdDate, 1, 7)")
    long savedSinceGoal(String uid);

    /** ממוצע החיסכון החודשי החיובי, לחישוב הזמן עד היעד. */
    @Query("SELECT COALESCE(AVG(netSavings), 0) FROM month_summaries WHERE uid = :uid AND netSavings > 0")
    double averagePositiveSavings(String uid);
}

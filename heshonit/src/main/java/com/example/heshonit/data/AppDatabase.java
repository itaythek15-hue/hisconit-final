package com.example.heshonit.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.heshonit.util.Categories;

@Database(
        entities = {User.class, Category.class, Income.class, Outcome.class, GoalEntity.class, MonthSummaryEntity.class},
        version = 2,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract IncomeDao incomeDao();
    public abstract OutcomeDao outcomeDao();
    public abstract GoalDao goalDao();
    public abstract MonthSummaryDao monthSummaryDao();

    private static volatile AppDatabase instance;

    /** חייבים לקרוא לפני כל הוספה, בגלל ה-ForeignKey לטבלת users. */
    public void ensureUser(String uid) {
        User u = new User();
        u.uid = uid;
        userDao().insert(u);
    }

    private static final Callback SEED = new Callback() {
        @Override
        public void onOpen(SupportSQLiteDatabase db) {
            for (String name : Categories.EXPENSE) {
                db.execSQL("INSERT OR IGNORE INTO categories (name) VALUES (?)", new Object[]{name});
            }
        }
    };

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "hisconit.db")
                            .fallbackToDestructiveMigration()
                            .addCallback(SEED)
                            .build();
                }
            }
        }
        return instance;
    }
}

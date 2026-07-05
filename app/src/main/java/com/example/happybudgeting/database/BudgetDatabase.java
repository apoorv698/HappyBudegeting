package com.example.happybudgeting.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {
                Expense.class,
                Category.class
        },
        version = 1,
        exportSchema = false
)
public abstract class BudgetDatabase extends RoomDatabase {

    private static BudgetDatabase INSTANCE;

    public abstract ExpenseDao expenseDao();

    public abstract CategoryDao categoryDao();

    public static synchronized BudgetDatabase getInstance(Context context) {

        if (INSTANCE == null) {

            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            BudgetDatabase.class,
                            "budget_database"
                    )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // we'll replace with Executor later
                    .build();
        }

        return INSTANCE;
    }
}
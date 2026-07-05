package com.example.happybudgeting.repository;

import android.content.Context;

import com.example.happybudgeting.database.BudgetDatabase;
import com.example.happybudgeting.database.Category;
import com.example.happybudgeting.database.Expense;

import java.util.List;

public class ExpenseRepository {

    private final BudgetDatabase database;

    public ExpenseRepository(Context context) {
        database = BudgetDatabase.getInstance(context);
    }

    // Expense

    public void insertExpense(Expense expense) {
        database.expenseDao().insertExpense(expense);
    }

    public void deleteExpense(Expense expense) {
        database.expenseDao().deleteExpense(expense);
    }

    public void updateExpense(Expense expense) {
        database.expenseDao().updateExpense(expense);
    }

    public List<Expense> getAllExpenses() {
        return database.expenseDao().getAllExpenses();
    }

    public List<Expense> getExpenses(long start, long end) {
        return database.expenseDao().getExpensesBetween(start, end);
    }

    public double getTotalSpent(long start, long end) {

        Double value = database.expenseDao()
                .getTotalSpent(start, end);

        return value == null ? 0 : value;
    }

    // Category

    public void insertCategory(Category category) {
        database.categoryDao().insertCategory(category);
    }

    public List<Category> getCategories() {
        return database.categoryDao().getAllCategories();
    }

    public boolean hasCategories() {
        return database.categoryDao().getCategoryCount() > 0;
    }
}
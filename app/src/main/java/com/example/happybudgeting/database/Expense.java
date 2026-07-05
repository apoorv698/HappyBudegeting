package com.example.happybudgeting.database;
import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity(tableName = "expenses")
public class Expense {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private double amount;

    private String category;

    // Stored as milliseconds since epoch
    private long date;

    public Expense() {
    }

    public Expense(double amount, String category, long date) {
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    // ---------- Getters ----------

    public int getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public long getDate() {
        return date;
    }

    // ---------- Setters ----------

    public void setId(int id) {
        this.id = id;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDate(long date) {
        this.date = date;
    }
}
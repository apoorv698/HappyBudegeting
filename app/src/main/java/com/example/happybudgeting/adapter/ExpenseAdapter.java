package com.example.happybudgeting.adapter;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happybudgeting.R;
import com.example.happybudgeting.database.Expense;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    public interface OnExpenseClickListener {
        void onEdit(Expense expense);
        void onDelete(Expense expense);
    }

    private final List<Expense> expenseList;
    private final OnExpenseClickListener listener;

    private final NumberFormat currencyFormatter =
            NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public ExpenseAdapter(List<Expense> expenseList,
                          OnExpenseClickListener listener) {
        this.expenseList = expenseList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Expense expense = expenseList.get(position);

        holder.tvAmount.setText(
                currencyFormatter.format(expense.getAmount()));

        holder.tvCategory.setText(expense.getCategory());

        holder.tvDate.setText(
                dateFormat.format(new Date(expense.getDate())));

        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {
                listener.onEdit(expense);
            }

        });

        holder.itemView.setOnLongClickListener(v -> {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Expense")
                    .setMessage("Delete this expense?")
                    .setPositiveButton("Delete",
                            (dialog, which) -> {

                                if (listener != null) {
                                    listener.onDelete(expense);
                                }

                            })
                    .setNegativeButton("Cancel", null)
                    .show();

            return true;
        });

    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public void updateData(List<Expense> expenses) {

        expenseList.clear();

        expenseList.addAll(expenses);

        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvAmount;
        TextView tvCategory;
        TextView tvDate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
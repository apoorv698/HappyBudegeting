package com.example.happybudgeting.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.happybudgeting.R;
import com.example.happybudgeting.database.Category;
import com.example.happybudgeting.database.Expense;
import com.example.happybudgeting.adapter.ExpenseAdapter;
import com.example.happybudgeting.repository.ExpenseRepository;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddExpenseFragment extends Fragment
        implements ExpenseAdapter.OnExpenseClickListener {

    private EditText etAmount;
    private EditText etDate;
    private Spinner spCategory;
    private TextView tvAddCategory;
    private Button btnAddExpense;
    private RecyclerView rvExpenses;

    private ExpenseRepository repository;

    private ExpenseAdapter expenseAdapter;

    private ArrayList<String> categoryList;

    private ArrayAdapter<String> spinnerAdapter;

    private ArrayList<Expense> expenseList;

    private long selectedDate;

    public AddExpenseFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_add_expense,
                container,
                false);

        repository = new ExpenseRepository(requireContext());

        etAmount = view.findViewById(R.id.etAmount);
        etDate = view.findViewById(R.id.etDate);
        spCategory = view.findViewById(R.id.spCategory);
        tvAddCategory = view.findViewById(R.id.tvAddCategory);
        btnAddExpense = view.findViewById(R.id.btnAddExpense);
        rvExpenses = view.findViewById(R.id.rvExpenses);

        selectedDate = System.currentTimeMillis();

        initializeRecyclerView();

        initializeCategories();

        updateCurrentDate();

        loadExpenses();

        etDate.setOnClickListener(v -> openDatePicker());

        tvAddCategory.setOnClickListener(v -> showCategoryDialog());

        btnAddExpense.setOnClickListener(v -> saveExpense());

        return view;
    }

    private void initializeRecyclerView() {

        expenseList = new ArrayList<>();

        expenseAdapter =
                new ExpenseAdapter(
                        expenseList,
                        this);

        rvExpenses.setLayoutManager(
                new LinearLayoutManager(getContext()));

        rvExpenses.setAdapter(expenseAdapter);
    }

    private void initializeCategories() {

        categoryList = new ArrayList<>();

        if (!repository.hasCategories()) {

            repository.insertCategory(new Category("Food"));
            repository.insertCategory(new Category("EatingOut"));
            repository.insertCategory(new Category("Shopping"));
            repository.insertCategory(new Category("Utilities"));
            repository.insertCategory(new Category("Rent"));
            repository.insertCategory(new Category("Groceries"));
            repository.insertCategory(new Category("Transport"));
            repository.insertCategory(new Category("Entertainment"));
            repository.insertCategory(new Category("Health/Medicine"));
        }

        List<Category> categories =
                repository.getCategories();

        categoryList.clear();

        for (Category category : categories) {

            categoryList.add(category.getName());

        }

        spinnerAdapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_dropdown_item,
                        categoryList);

        spCategory.setAdapter(spinnerAdapter);
    }

    private void updateCurrentDate() {

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "dd MMM yyyy",
                        Locale.getDefault());

        etDate.setText(
                sdf.format(
                        new Date(selectedDate)));
    }

    private void openDatePicker() {

        MaterialDatePicker<Long> picker =
                MaterialDatePicker.Builder
                        .datePicker()
                        .setSelection(selectedDate)
                        .build();

        picker.show(
                getParentFragmentManager(),
                "DATE_PICKER");

        picker.addOnPositiveButtonClickListener(selection -> {

            selectedDate = selection;

            updateCurrentDate();

        });

    }

    private void showCategoryDialog() {

        EditText input =
                new EditText(requireContext());

        input.setHint("Category Name");

        new AlertDialog.Builder(requireContext())
                .setTitle("Add Category")
                .setView(input)
                .setPositiveButton("Save",
                        (dialog, which) -> {

                            String value =
                                    input.getText()
                                            .toString()
                                            .trim();

                            if (TextUtils.isEmpty(value)) {

                                Toast.makeText(
                                                getContext(),
                                                "Enter category",
                                                Toast.LENGTH_SHORT)
                                        .show();

                                return;
                            }

                            repository.insertCategory(
                                    new Category(value));

                            initializeCategories();

                        })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void saveExpense() {

        String amountString = etAmount.getText().toString().trim();

        if (TextUtils.isEmpty(amountString)) {

            etAmount.setError("Enter amount");
            etAmount.requestFocus();
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountString);
        } catch (NumberFormatException e) {

            etAmount.setError("Invalid amount");
            return;
        }

        String category = spCategory.getSelectedItem().toString();

        Expense expense = new Expense(
                amount,
                category,
                selectedDate
        );

        repository.insertExpense(expense);

        String msg="Expense Added";

        String cat = category.toLowerCase();

        switch (cat) {
            case "food":
                msg = "Healthy baby";
                break;
            case "utilities":
            case "rent":
                msg = "Adult baby";
                break;
            case "fuel":
            case "petrol":
                msg = "Baby Driver";
                break;
            case "travel":
                msg = "Happy Journey";
                break;
        }

        Toast.makeText(
                getContext(),
                msg,
                Toast.LENGTH_SHORT
        ).show();

        etAmount.setText("");

        spCategory.setSelection(0);

        selectedDate = System.currentTimeMillis();

        updateCurrentDate();

        loadExpenses();
    }

    private void loadExpenses() {

        List<Expense> expenses = repository.getAllExpenses();

        expenseAdapter.updateData(expenses);
    }

    public void onEdit(Expense expense) {

        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_edit_expense, null);

        EditText etEditAmount =
                dialogView.findViewById(R.id.etEditAmount);

        Spinner spEditCategory =
                dialogView.findViewById(R.id.spEditCategory);

        EditText etEditDate =
                dialogView.findViewById(R.id.etEditDate);

        etEditAmount.setText(
                String.valueOf(expense.getAmount()));

        long editDate = expense.getDate();

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "dd MMM yyyy",
                        Locale.getDefault());

        etEditDate.setText(
                sdf.format(new Date(editDate)));

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_dropdown_item,
                        categoryList);

        spEditCategory.setAdapter(adapter);

        int position =
                categoryList.indexOf(expense.getCategory());

        if (position >= 0)
            spEditCategory.setSelection(position);

        final long[] selectedEditDate = {expense.getDate()};

        etEditDate.setOnClickListener(v -> {

            MaterialDatePicker<Long> picker =
                    MaterialDatePicker.Builder
                            .datePicker()
                            .setSelection(selectedEditDate[0])
                            .build();

            picker.show(
                    getParentFragmentManager(),
                    "EDIT_DATE");

            picker.addOnPositiveButtonClickListener(selection -> {

                selectedEditDate[0] = selection;

                etEditDate.setText(
                        sdf.format(new Date(selection)));

            });

        });

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Expense")
                .setView(dialogView)
                .setPositiveButton("Save",
                        (dialog, which) -> {

                            String value =
                                    etEditAmount.getText()
                                            .toString()
                                            .trim();

                            if (TextUtils.isEmpty(value))
                                return;

                            expense.setAmount(
                                    Double.parseDouble(value));

                            expense.setCategory(
                                    spEditCategory
                                            .getSelectedItem()
                                            .toString());

                            expense.setDate(selectedEditDate[0]);

                            repository.updateExpense(expense);

                            loadExpenses();

                            Toast.makeText(
                                            getContext(),
                                            "Expense Updated",
                                            Toast.LENGTH_SHORT)
                                    .show();

                        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void onDelete(Expense expense) {

        repository.deleteExpense(expense);

        loadExpenses();

        Toast.makeText(
                        getContext(),
                        "Expense Deleted",
                        Toast.LENGTH_SHORT)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadExpenses();
    }

}
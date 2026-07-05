package com.example.happybudgeting.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.happybudgeting.R;
import com.example.happybudgeting.database.Expense;
import com.example.happybudgeting.repository.ExpenseRepository;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class AnalyticsFragment extends Fragment {

    private PieChart pieChart;
    private LineChart lineChart;

    private TextView tvTotal;

    private MaterialButtonToggleGroup toggleGroup;

    private ExpenseRepository repository;

    private List<Expense> currentExpenses;

    private long startDate;
    private long endDate;

    public AnalyticsFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_analytics,
                container,
                false);

        pieChart = view.findViewById(R.id.pieChart);
        lineChart = view.findViewById(R.id.lineChart);
        tvTotal = view.findViewById(R.id.tvTotal);
        toggleGroup = view.findViewById(R.id.toggleGroup);

        repository = new ExpenseRepository(requireContext());

        setupCharts();

        showMonthly();

        toggleGroup.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {

                    if (!isChecked)
                        return;

                    if (checkedId == R.id.week) {

                        showWeekly();

                    } else if (checkedId == R.id.month) {

                        showMonthly();

                    } else if (checkedId == R.id.quarter) {

                        showQuarterly();

                    } else if (checkedId == R.id.half) {

                        showHalfYearly();

                    } else if (checkedId == R.id.year) {

                        showYearly();
                    }

                });

        return view;
    }

    private void setupCharts() {

        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(false);
        pieChart.setEntryLabelColor(R.color.secondary);
        pieChart.setCenterText("Expenses");
        pieChart.animateY(700);

        lineChart.getDescription().setEnabled(false);
        lineChart.animateX(700);

        lineChart.getAxisRight().setEnabled(false);

        lineChart.getXAxis().setGranularity(1f);

        lineChart.getLegend().setEnabled(true);

    }

    private void showWeekly() {

        Calendar calendar = Calendar.getInstance();

        endDate = calendar.getTimeInMillis();

        calendar.add(Calendar.DAY_OF_YEAR, -6);

        startDate = calendar.getTimeInMillis();

        loadData();
    }

    private void showMonthly() {

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.DAY_OF_MONTH, 1);

        startDate = calendar.getTimeInMillis();

        calendar.add(Calendar.MONTH, 1);

        calendar.add(Calendar.MILLISECOND, -1);

        endDate = calendar.getTimeInMillis();

        loadData();
    }

    private void showQuarterly() {

        Calendar calendar = Calendar.getInstance();

        int month = calendar.get(Calendar.MONTH);

        int quarterStart = month - (month % 3);

        calendar.set(Calendar.MONTH, quarterStart);

        calendar.set(Calendar.DAY_OF_MONTH, 1);

        startDate = calendar.getTimeInMillis();

        calendar.add(Calendar.MONTH, 3);

        calendar.add(Calendar.MILLISECOND, -1);

        endDate = calendar.getTimeInMillis();

        loadData();
    }

    private void showHalfYearly() {

        Calendar calendar = Calendar.getInstance();

        int month = calendar.get(Calendar.MONTH);

        if (month < 6)
            calendar.set(Calendar.MONTH, 0);
        else
            calendar.set(Calendar.MONTH, 6);

        calendar.set(Calendar.DAY_OF_MONTH, 1);

        startDate = calendar.getTimeInMillis();

        calendar.add(Calendar.MONTH, 6);

        calendar.add(Calendar.MILLISECOND, -1);

        endDate = calendar.getTimeInMillis();

        loadData();
    }

    private void showYearly() {

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.MONTH, Calendar.JANUARY);

        calendar.set(Calendar.DAY_OF_MONTH, 1);

        startDate = calendar.getTimeInMillis();

        calendar.add(Calendar.YEAR, 1);

        calendar.add(Calendar.MILLISECOND, -1);

        endDate = calendar.getTimeInMillis();

        loadData();
    }

    private void loadData() {

        currentExpenses =
                repository.getExpenses(startDate, endDate);

        double total =
                repository.getTotalSpent(startDate, endDate);

        NumberFormat formatter =
                NumberFormat.getCurrencyInstance(
                        new Locale("en", "IN"));

        tvTotal.setText(
                formatter.format(total));

        updatePieChart();

        updateLineChart();
    }
    private void updatePieChart() {

        if (currentExpenses == null || currentExpenses.isEmpty()) {

            pieChart.clear();
            pieChart.setNoDataText("No expenses found");
            pieChart.invalidate();
            return;
        }

        HashMap<String, Float> categoryMap = new HashMap<>();

        for (Expense expense : currentExpenses) {

            String category = expense.getCategory();

            float amount = (float) expense.getAmount();

            if (categoryMap.containsKey(category)) {

                categoryMap.put(
                        category,
                        categoryMap.get(category) + amount);

            } else {

                categoryMap.put(category, amount);
            }
        }

        ArrayList<com.github.mikephil.charting.data.PieEntry> entries =
                new ArrayList<>();

        for (String key : categoryMap.keySet()) {

            entries.add(
                    new com.github.mikephil.charting.data.PieEntry(
                            categoryMap.get(key),
                            key
                    )
            );
        }

        com.github.mikephil.charting.data.PieDataSet dataSet =
                new com.github.mikephil.charting.data.PieDataSet(
                        entries,
                        "Category Wise Spending");

        ArrayList<Integer> colors = new ArrayList<>();

        colors.add(Color.parseColor("#4CAF50"));
        colors.add(Color.parseColor("#2196F3"));
        colors.add(Color.parseColor("#FF9800"));
        colors.add(Color.parseColor("#9C27B0"));
        colors.add(Color.parseColor("#F44336"));
        colors.add(Color.parseColor("#009688"));
        colors.add(Color.parseColor("#3F51B5"));
        colors.add(Color.parseColor("#795548"));
        colors.add(Color.parseColor("#607D8B"));
        colors.add(Color.parseColor("#8BC34A"));
        colors.add(Color.parseColor("#E91E63"));
        colors.add(Color.parseColor("#FFC107"));

        dataSet.setColors(colors);

        dataSet.setSliceSpace(3f);

        dataSet.setValueTextSize(13f);

        dataSet.setValueTextColor(Color.WHITE);

        com.github.mikephil.charting.data.PieData pieData =
                new com.github.mikephil.charting.data.PieData(dataSet);

        pieData.setDrawValues(true);

        pieChart.setData(pieData);

        pieChart.setDrawHoleEnabled(true);

        pieChart.setHoleRadius(50f);

        pieChart.setTransparentCircleRadius(55f);

        pieChart.setCenterText("Expenses");

        pieChart.setCenterTextSize(18f);

        pieChart.getLegend().setEnabled(true);

        pieChart.getDescription().setEnabled(false);

        pieChart.animateY(800);

        pieChart.invalidate();
    }
    private void updateLineChart() {

        if (currentExpenses == null || currentExpenses.isEmpty()) {

            lineChart.clear();
            lineChart.setNoDataText("No expense data available");
            lineChart.invalidate();
            return;
        }

        HashMap<Integer, Float> dayWiseAmount = new HashMap<>();

        Calendar calendar = Calendar.getInstance();

        for (Expense expense : currentExpenses) {

            calendar.setTimeInMillis(expense.getDate());

            int day = calendar.get(Calendar.DAY_OF_MONTH);

            float amount = (float) expense.getAmount();

            if (dayWiseAmount.containsKey(day)) {

                dayWiseAmount.put(
                        day,
                        dayWiseAmount.get(day) + amount
                );

            } else {

                dayWiseAmount.put(day, amount);
            }
        }

        ArrayList<com.github.mikephil.charting.data.Entry> entries =
                new ArrayList<>();

        ArrayList<Integer> sortedDays =
                new ArrayList<>(dayWiseAmount.keySet());

        java.util.Collections.sort(sortedDays);

        for (Integer day : sortedDays) {

            entries.add(
                    new com.github.mikephil.charting.data.Entry(
                            day,
                            dayWiseAmount.get(day)
                    )
            );
        }

        com.github.mikephil.charting.data.LineDataSet dataSet =
                new com.github.mikephil.charting.data.LineDataSet(
                        entries,
                        "Daily Spending"
                );

        dataSet.setColor(Color.parseColor("#2962FF"));
        dataSet.setCircleColor(Color.parseColor("#2962FF"));

        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(4f);

        dataSet.setDrawCircleHole(false);

        dataSet.setValueTextSize(11f);

        dataSet.setMode(
                com.github.mikephil.charting.data.LineDataSet.Mode.CUBIC_BEZIER
        );

        dataSet.setDrawFilled(true);

        dataSet.setFillColor(
                Color.parseColor("#BBDEFB")
        );

        com.github.mikephil.charting.data.LineData lineData =
                new com.github.mikephil.charting.data.LineData(dataSet);

        lineChart.setData(lineData);

        lineChart.getAxisLeft().setTextColor(Color.DKGRAY);
        lineChart.getAxisLeft().setAxisMinimum(0f);

        lineChart.getXAxis().setTextColor(Color.DKGRAY);
        lineChart.getXAxis().setPosition(
                com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
        );

        lineChart.getXAxis().setDrawGridLines(false);

        lineChart.getAxisLeft().setDrawGridLines(true);

        lineChart.getAxisRight().setEnabled(false);

        lineChart.getLegend().setEnabled(true);

        lineChart.getDescription().setEnabled(false);

        lineChart.animateX(800);

        lineChart.invalidate();
    }

}
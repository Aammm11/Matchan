package com.example.matchan.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.FragmentReportsBinding;
import com.example.matchan.utils.SharedPrefsManager;
import com.example.matchan.utils.Utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportsFragment extends Fragment {
    private FragmentReportsBinding binding;
    private SharedPrefsManager prefsManager;
    private Calendar startDate;
    private Calendar endDate;
    private SimpleDateFormat dateFormat;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        prefsManager = new SharedPrefsManager(requireContext());
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        initializeDates();
        setupClickListeners();
        loadSalesReport();
    }

    private void initializeDates() {
        startDate = Calendar.getInstance();
        endDate = Calendar.getInstance();
        
        // Default to current month
        startDate.set(Calendar.DAY_OF_MONTH, 1);
        
        updateDateDisplays();
    }

    private void setupClickListeners() {
        binding.btnStartDate.setOnClickListener(v -> showDatePicker(true));
        binding.btnEndDate.setOnClickListener(v -> showDatePicker(false));
        binding.btnGenerateReport.setOnClickListener(v -> loadSalesReport());
        binding.swipeRefreshLayout.setOnRefreshListener(this::loadSalesReport);
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = isStartDate ? startDate : endDate;
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateDisplays();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }

    private void updateDateDisplays() {
        SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        binding.btnStartDate.setText(displayFormat.format(startDate.getTime()));
        binding.btnEndDate.setText(displayFormat.format(endDate.getTime()));
    }

    private void loadSalesReport() {
        binding.swipeRefreshLayout.setRefreshing(true);
        binding.progressBar.setVisibility(View.VISIBLE);
        
        String authHeader = prefsManager.getAuthorizationHeader();
        String startDateStr = dateFormat.format(startDate.getTime());
        String endDateStr = dateFormat.format(endDate.getTime());
        
        ApiClient.getApiService().getSalesReport(authHeader, ApiClient.API_KEY, startDateStr, endDateStr)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        binding.progressBar.setVisibility(View.GONE);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            displayReportData(response.body());
                        } else {
                            Toast.makeText(getContext(), "Gagal memuat laporan", Toast.LENGTH_SHORT).show();
                            showEmptyState();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        binding.progressBar.setVisibility(View.GONE);
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        showEmptyState();
                    }
                });
    }

    private void displayReportData(Map<String, Object> reportData) {
        binding.cardReportSummary.setVisibility(View.VISIBLE);
        binding.tvEmptyState.setVisibility(View.GONE);
        
        // Extract data from response
        double totalSales = getDoubleValue(reportData, "total_sales");
        int totalTransactions = getIntValue(reportData, "total_transactions");
        int totalProducts = getIntValue(reportData, "total_products_sold");
        double averageTransaction = getDoubleValue(reportData, "average_transaction");
        
        // Display summary
        binding.tvTotalSales.setText(Utils.formatCurrency(totalSales));
        binding.tvTotalTransactions.setText(String.valueOf(totalTransactions));
        binding.tvTotalProducts.setText(String.valueOf(totalProducts));
        binding.tvAverageTransaction.setText(Utils.formatCurrency(averageTransaction));
        
        // Display period
        SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        String period = displayFormat.format(startDate.getTime()) + " - " + displayFormat.format(endDate.getTime());
        binding.tvReportPeriod.setText("Periode: " + period);
    }

    private void showEmptyState() {
        binding.cardReportSummary.setVisibility(View.GONE);
        binding.tvEmptyState.setVisibility(View.VISIBLE);
    }

    private double getDoubleValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return 0.0;
    }

    private int getIntValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return 0;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

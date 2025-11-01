package com.example.matchan.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.matchan.adapters.OrderAdapter;
import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.FragmentHistoryBinding;
import com.example.matchan.models.Order;
import com.example.matchan.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryFragment extends Fragment {
    private FragmentHistoryBinding binding;
    private OrderAdapter adapter;
    private List<Order> orderList;
    private SharedPrefsManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        prefsManager = new SharedPrefsManager(requireContext());
        orderList = new ArrayList<>();
        
        setupRecyclerView();
        setupClickListeners();
        loadOrders();
    }

    private void setupRecyclerView() {
        adapter = new OrderAdapter(orderList);
        binding.recyclerViewHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewHistory.setAdapter(adapter);
    }

    private void setupClickListeners() {
        binding.swipeRefreshLayout.setOnRefreshListener(this::loadOrders);
    }

    private void loadOrders() {
        binding.swipeRefreshLayout.setRefreshing(true);
        
        String authHeader = prefsManager.getAuthorizationHeader();
        String userIdEq = "eq." + prefsManager.getUserId();
        
        ApiClient.getApiService().getOrders(authHeader, ApiClient.API_KEY, userIdEq, "created_at.desc", 50)
                .enqueue(new Callback<List<Order>>() {
                    @Override
                    public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            orderList.clear();
                            orderList.addAll(response.body());
                            adapter.notifyDataSetChanged();
                            
                            binding.tvEmptyState.setVisibility(orderList.isEmpty() ? View.VISIBLE : View.GONE);

                            // Fetch items for all orders in a single request for performance
                            fetchItemsForAllOrders();
                        } else {
                            Toast.makeText(getContext(), "Gagal memuat riwayat transaksi", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Order>> call, Throwable t) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchItemsForAllOrders() {
        if (orderList.isEmpty()) return;
        String authHeader = prefsManager.getAuthorizationHeader();
        String select = "id,order_id,product_id,qty,price,product:products(id,name)";

        StringBuilder inBuilder = new StringBuilder("in.(");
        for (int i = 0; i < orderList.size(); i++) {
            String id = orderList.get(i).getId();
            if (id == null) continue;
            inBuilder.append(id);
            if (i < orderList.size() - 1) inBuilder.append(",");
        }
        inBuilder.append(")");

        String orderIdIn = inBuilder.toString();

        ApiClient.getApiService().getOrderItemsWithProduct(authHeader, ApiClient.API_KEY, orderIdIn, select)
                .enqueue(new Callback<List<com.example.matchan.models.OrderItem>>() {
                    @Override
                    public void onResponse(Call<List<com.example.matchan.models.OrderItem>> call, Response<List<com.example.matchan.models.OrderItem>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            // Group items by order_id
                            java.util.Map<String, java.util.List<com.example.matchan.models.OrderItem>> map = new java.util.HashMap<>();
                            for (com.example.matchan.models.OrderItem it : response.body()) {
                                if (it.getOrderId() == null) continue;
                                map.computeIfAbsent(it.getOrderId(), k -> new java.util.ArrayList<>()).add(it);
                            }

                            for (int i = 0; i < orderList.size(); i++) {
                                Order o = orderList.get(i);
                                java.util.List<com.example.matchan.models.OrderItem> items = map.get(o.getId());
                                if (items != null) o.setOrderItems(items);
                            }
                            adapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<com.example.matchan.models.OrderItem>> call, Throwable t) {
                        // Keep list visible on failure
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

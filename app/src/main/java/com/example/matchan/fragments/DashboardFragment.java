package com.example.matchan.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.TextView;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.matchan.adapters.OrderAdapter;
import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.FragmentDashboardBinding;
import com.example.matchan.models.Order;
import com.example.matchan.models.OrdersRevenueAggregate;
import com.example.matchan.models.TopProductAggregate;
import com.example.matchan.utils.SharedPrefsManager;
import com.example.matchan.utils.Utils;
import com.example.matchan.activities.LoginActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private SharedPrefsManager prefs;

    private OrderAdapter recentOrdersAdapter;
    private TopProductAdapter topProductAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    private void fetchAndSumRevenueFallback(String auth, String userIdEq) {
        ApiClient.getApiService().getOrders(auth, ApiClient.API_KEY, userIdEq, "created_at.desc", 1000)
                .enqueue(new Callback<List<Order>>() {
                    @Override
                    public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                        if (!isAdded() || binding == null) return;
                        if (response.code() == 401) { handleUnauthorized(); return; }
                        if (response.isSuccessful() && response.body() != null) {
                            double sum = 0.0;
                            for (Order o : response.body()) {
                                sum += o.getSubtotal();
                            }
                            binding.tvTotalRevenue.setText(Utils.formatCurrency(sum));
                        } else {
                            binding.tvTotalRevenue.setText(Utils.formatCurrency(0));
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Order>> call, Throwable t) {
                        if (!isAdded() || binding == null) return;
                        binding.tvTotalRevenue.setText(Utils.formatCurrency(0));
                    }
                });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefs = new SharedPrefsManager(requireContext());

        setupLists();
        loadDashboardData();
    }

    private void setupLists() {
        // Top products
        topProductAdapter = new TopProductAdapter(new ArrayList<>());
        binding.rvTopProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvTopProducts.setAdapter(topProductAdapter);

        // Recent orders
        recentOrdersAdapter = new OrderAdapter(new ArrayList<>());
        binding.rvRecentOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvRecentOrders.setAdapter(recentOrdersAdapter);
    }

    private void loadDashboardData() {
        String auth = prefs.getAuthorizationHeader();
        String userIdEq = "eq." + prefs.getUserId();

        // Total transactions via count header
        ApiClient.getApiService().getOrdersForCount(auth, ApiClient.API_KEY, userIdEq, "id", 1)
                .enqueue(new Callback<List<Order>>() {
                    @Override
                    public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                        if (!isAdded() || binding == null) return;
                        if (response.code() == 401) { handleUnauthorized(); return; }
                        if (response.isSuccessful()) {
                            String contentRange = response.headers().get("Content-Range");
                            long total = parseTotalFromContentRange(contentRange);
                            binding.tvTotalTransactions.setText(String.valueOf(total));
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Order>> call, Throwable t) { }
                });

        // Total revenue (sum of subtotal)
        ApiClient.getApiService().getOrdersRevenue(auth, ApiClient.API_KEY, userIdEq, "total_revenue:sum(subtotal)")
                .enqueue(new Callback<List<OrdersRevenueAggregate>>() {
                    @Override
                    public void onResponse(Call<List<OrdersRevenueAggregate>> call, Response<List<OrdersRevenueAggregate>> response) {
                        if (!isAdded() || binding == null) return;
                        if (response.code() == 401) { handleUnauthorized(); return; }
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            double totalRevenue = response.body().get(0).getSubtotalSum();
                            binding.tvTotalRevenue.setText(Utils.formatCurrency(totalRevenue));
                        } else {
                            // Fallback: fetch orders and sum subtotals client-side
                            fetchAndSumRevenueFallback(auth, userIdEq);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<OrdersRevenueAggregate>> call, Throwable t) {
                        if (!isAdded() || binding == null) return;
                        // Fallback: fetch orders and sum subtotals client-side
                        fetchAndSumRevenueFallback(auth, userIdEq);
                    }
                });

        // Top 2 products by quantity
        ApiClient.getApiService().getTopProducts(
                auth,
                ApiClient.API_KEY,
                "product:product_id(*),product_id,qty.sum",
                "product_id",
                "qty.sum.desc",
                2
        ).enqueue(new Callback<List<TopProductAggregate>>() {
            @Override
            public void onResponse(Call<List<TopProductAggregate>> call, Response<List<TopProductAggregate>> response) {
                if (!isAdded() || binding == null) return;
                if (response.code() == 401) { handleUnauthorized(); return; }
                if (response.isSuccessful() && response.body() != null) {
                    topProductAdapter.setItems(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<TopProductAggregate>> call, Throwable t) { }
        });

        // Recent 5 orders
        ApiClient.getApiService().getOrders(auth, ApiClient.API_KEY, userIdEq, "created_at.desc", 5)
                .enqueue(new Callback<List<Order>>() {
                    @Override
                    public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                        if (!isAdded() || binding == null) return;
                        if (response.code() == 401) { handleUnauthorized(); return; }
                        if (response.isSuccessful() && response.body() != null) {
                            recentOrdersAdapter.setItems(response.body());
                        } else {
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Gagal memuat transaksi terbaru", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Order>> call, Throwable t) {
                        if (!isAdded() || binding == null) return;
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void handleUnauthorized() {
        if (!isAdded()) return;
        prefs.clearSession();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    private long parseTotalFromContentRange(String contentRange) {
        // format: items 0-0/123 or */123
        if (contentRange == null) return 0;
        int slash = contentRange.lastIndexOf('/')
;        if (slash == -1) return 0;
        try { return Long.parseLong(contentRange.substring(slash + 1).trim()); } catch (Exception e) { return 0; }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

class TopProductAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<TopProductAdapter.VH> {
    private List<TopProductAggregate> items;

    TopProductAdapter(List<TopProductAggregate> items) { this.items = items; }

    void setItems(List<TopProductAggregate> newItems) { this.items = newItems; notifyDataSetChanged(); }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(com.example.matchan.R.layout.item_top_product, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH holder, int position) {
        TopProductAggregate agg = items.get(position);
        String name = agg.getProduct() != null ? agg.getProduct().getName() : "Produk";
        holder.tvName.setText(name);
        holder.tvQty.setText("Terjual: " + ((int) agg.getQtySum()));
    }

    @Override public int getItemCount() { return items != null ? items.size() : 0; }

    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        TextView tvName; TextView tvQty;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(com.example.matchan.R.id.tv_product_name);
            tvQty = itemView.findViewById(com.example.matchan.R.id.tv_qty_sold);
        }
    }
}

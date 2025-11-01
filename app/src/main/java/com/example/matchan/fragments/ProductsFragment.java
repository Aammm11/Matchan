package com.example.matchan.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.matchan.activities.AddProductActivity;
import com.example.matchan.adapters.ProductAdapter;
import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.FragmentProductsBinding;
import com.example.matchan.models.Product;
import com.example.matchan.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductsFragment extends Fragment {
    private FragmentProductsBinding binding;
    private ProductAdapter adapter;
    private List<Product> productList;
    private SharedPrefsManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        prefsManager = new SharedPrefsManager(requireContext());
        productList = new ArrayList<>();
        
        setupRecyclerView();
        setupClickListeners();
        loadProducts();
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(productList, new ProductAdapter.OnProductClickListener() {
            @Override
            public void onEditClick(Product product) {
                Intent intent = new Intent(getActivity(), AddProductActivity.class);
                intent.putExtra("product_id", product.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Product product) {
                deleteProduct(product);
            }
        });
        
        binding.recyclerViewProducts.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerViewProducts.setAdapter(adapter);
    }

    private void setupClickListeners() {
        binding.fabAddProduct.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddProductActivity.class);
            startActivity(intent);
        });

        binding.swipeRefreshLayout.setOnRefreshListener(this::loadProducts);
    }

    private void loadProducts() {
        binding.swipeRefreshLayout.setRefreshing(true);
        
        String authHeader = prefsManager.getAuthorizationHeader();
        
        ApiClient.getApiService().getProducts(authHeader, ApiClient.API_KEY)
                .enqueue(new Callback<List<Product>>() {
                    @Override
                    public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            productList.clear();
                            productList.addAll(response.body());
                            adapter.notifyDataSetChanged();
                            
                            binding.tvEmptyState.setVisibility(productList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(getContext(), "Gagal memuat produk", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable t) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteProduct(Product product) {
        String authHeader = prefsManager.getAuthorizationHeader();
        String idFilter = "eq." + product.getId();

        ApiClient.getApiService().deleteProduct(authHeader, ApiClient.API_KEY, idFilter)
                .enqueue(new Callback<List<Product>>() {
                    @Override
                    public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                        if (response.code() == 401) {
                            Toast.makeText(getContext(), "Sesi berakhir, silakan login ulang", Toast.LENGTH_SHORT).show();
                            prefsManager.clearSession();
                            startActivity(new Intent(requireContext(), com.example.matchan.activities.LoginActivity.class)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                            if (getActivity() != null) getActivity().finish();
                            return;
                        }

                        if (response.isSuccessful()) {
                            productList.remove(product);
                            adapter.notifyDataSetChanged();
                            if (response.body() != null && response.body().isEmpty()) {
                                Toast.makeText(getContext(), "Permintaan terkirim, tetapi tidak ada baris terhapus (cek izin)", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(getContext(), "Produk berhasil dihapus", Toast.LENGTH_SHORT).show();
                            }
                            
                            binding.tvEmptyState.setVisibility(productList.isEmpty() ? View.VISIBLE : View.GONE);
                            
                            // Ensure we sync with backend state
                            loadProducts();
                        } else {
                            Toast.makeText(getContext(), "Gagal menghapus produk (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable t) {
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProducts();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

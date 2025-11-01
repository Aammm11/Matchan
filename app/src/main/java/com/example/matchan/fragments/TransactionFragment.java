package com.example.matchan.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.matchan.adapters.CartAdapter;
import com.example.matchan.adapters.ProductSelectionAdapter;
import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.FragmentTransactionBinding;
import com.example.matchan.models.CartItem;
import com.example.matchan.models.Order;
import com.example.matchan.models.OrderItem;
import com.example.matchan.models.Product;
import com.example.matchan.utils.SharedPrefsManager;
import com.example.matchan.utils.Utils;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransactionFragment extends Fragment {
    private FragmentTransactionBinding binding;
    private ProductSelectionAdapter productAdapter;
    private CartAdapter cartAdapter;
    private List<Product> productList;
    private List<CartItem> cartItems;
    private SharedPrefsManager prefsManager;
    private double subtotal = 0.0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTransactionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        prefsManager = new SharedPrefsManager(requireContext());
        productList = new ArrayList<>();
        cartItems = new ArrayList<>();
        
        setupRecyclerViews();
        setupClickListeners();
        loadProducts();
        updateTotals();
    }

    private void setupRecyclerViews() {
        // Product selection RecyclerView
        productAdapter = new ProductSelectionAdapter(productList, product -> addToCart(product));
        binding.recyclerViewProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewProducts.setAdapter(productAdapter);

        // Cart RecyclerView
        cartAdapter = new CartAdapter(cartItems, new CartAdapter.OnCartItemClickListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQuantity) {
                if (newQuantity <= 0) {
                    cartItems.remove(item);
                } else {
                    item.setQuantity(newQuantity);
                }
                cartAdapter.notifyDataSetChanged();
                updateTotals();
            }

            @Override
            public void onRemoveItem(CartItem item) {
                cartItems.remove(item);
                cartAdapter.notifyDataSetChanged();
                updateTotals();
            }
        });
        binding.recyclerViewCart.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewCart.setAdapter(cartAdapter);
    }

    private void setupClickListeners() {
        binding.btnProcessOrder.setOnClickListener(v -> processOrder());
        
        binding.etCash.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateChange();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadProducts() {
        String authHeader = prefsManager.getAuthorizationHeader();
        
        ApiClient.getApiService().getProducts(authHeader, ApiClient.API_KEY)
                .enqueue(new Callback<List<Product>>() {
                    @Override
                    public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            productList.clear();
                            productList.addAll(response.body());
                            productAdapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(getContext(), "Gagal memuat produk", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable t) {
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void addToCart(Product product) {
        // Check if product already in cart
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.addQuantity(1);
                cartAdapter.notifyDataSetChanged();
                updateTotals();
                return;
            }
        }
        
        // Add new item to cart
        cartItems.add(new CartItem(product, 1));
        cartAdapter.notifyDataSetChanged();
        updateTotals();
    }

    private void updateTotals() {
        subtotal = 0.0;
        for (CartItem item : cartItems) {
            subtotal += item.getTotalPrice();
        }
        
        binding.tvSubtotal.setText(Utils.formatCurrency(subtotal));
        calculateChange();
    }

    private void calculateChange() {
        String cashText = binding.etCash.getText().toString().trim();
        if (!cashText.isEmpty()) {
            try {
                double cash = Double.parseDouble(cashText);
                double change = cash - subtotal;
                binding.tvChange.setText(Utils.formatCurrency(Math.max(0, change)));
                
                binding.btnProcessOrder.setEnabled(cash >= subtotal && !cartItems.isEmpty());
            } catch (NumberFormatException e) {
                binding.tvChange.setText(Utils.formatCurrency(0));
                binding.btnProcessOrder.setEnabled(false);
            }
        } else {
            binding.tvChange.setText(Utils.formatCurrency(0));
            binding.btnProcessOrder.setEnabled(false);
        }
    }

    private void processOrder() {
        if (cartItems.isEmpty()) {
            Toast.makeText(getContext(), "Keranjang kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        String customerName = binding.etCustomerName.getText().toString().trim();
        String cashText = binding.etCash.getText().toString().trim();
        
        if (customerName.isEmpty()) {
            binding.etCustomerName.setError("Nama customer tidak boleh kosong");
            return;
        }

        if (cashText.isEmpty()) {
            binding.etCash.setError("Jumlah uang tidak boleh kosong");
            return;
        }

        double cash = Double.parseDouble(cashText);
        if (cash < subtotal) {
            binding.etCash.setError("Uang tidak cukup");
            return;
        }

        double change = cash - subtotal;
        
        // Create order
        Order order = new Order(
            Utils.generateOrderNumber(),
            customerName,
            subtotal,
            cash,
            change,
            prefsManager.getUserId()
        );

        String authHeader = prefsManager.getAuthorizationHeader();
        
        ApiClient.getApiService().createOrder(authHeader, ApiClient.API_KEY, order)
                .enqueue(new Callback<Order>() {
                    @Override
                    public void onResponse(Call<Order> call, Response<Order> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Order createdOrder = response.body();
                            createOrderItems(createdOrder.getId());
                        } else {
                            Toast.makeText(getContext(), "Gagal membuat pesanan", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Order> call, Throwable t) {
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void createOrderItems(String orderId) {
        String authHeader = prefsManager.getAuthorizationHeader();
        int completedItems = 0;
        
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem(
                orderId,
                cartItem.getProduct().getId(),
                cartItem.getQuantity(),
                cartItem.getProduct().getPrice()
            );
            
            ApiClient.getApiService().createOrderItem(authHeader, ApiClient.API_KEY, orderItem)
                    .enqueue(new Callback<OrderItem>() {
                        @Override
                        public void onResponse(Call<OrderItem> call, Response<OrderItem> response) {
                            // This will be called for each item
                        }

                        @Override
                        public void onFailure(Call<OrderItem> call, Throwable t) {
                            // Handle individual item failure
                        }
                    });
        }
        
        // Clear cart and reset form
        cartItems.clear();
        cartAdapter.notifyDataSetChanged();
        binding.etCustomerName.setText("");
        binding.etCash.setText("");
        updateTotals();
        
        Toast.makeText(getContext(), "Transaksi berhasil!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh available products in case of additions/deletions elsewhere
        loadProducts();
    }
}

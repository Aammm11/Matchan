package com.example.matchan.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import android.content.Intent;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.ActivityAddProductBinding;
import com.example.matchan.models.Product;
import com.example.matchan.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddProductActivity extends AppCompatActivity {
    private ActivityAddProductBinding binding;
    private SharedPrefsManager prefsManager;
    private String productId;
    private boolean isEditMode = false;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        initPickImageLauncher();
        
        // Check if editing existing product
        productId = getIntent().getStringExtra("product_id");
        isEditMode = productId != null;
        
        setupUI();
        setupClickListeners();
        
        if (isEditMode) {
            loadProductData();
        }
    }

    private void initPickImageLauncher() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        Uri uri = data.getData();
                        if (uri != null) {
                            // Persist read permission so we can use the URI later
                            final int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            try {
                                getContentResolver().takePersistableUriPermission(uri, takeFlags);
                            } catch (Exception ignored) { }
                            selectedImageUri = uri;
                            binding.ivPreview.setImageURI(uri);
                            binding.etImageUrl.setText(uri.toString());
                        }
                    }
                }
        );
    }

    private void setupUI() {
        setTitle(isEditMode ? "Edit Produk" : "Tambah Produk");
        binding.btnSave.setText(isEditMode ? "Update" : "Simpan");
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSave.setOnClickListener(v -> saveProduct());
        binding.btnPickImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_LOCAL_ONLY, true);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            pickImageLauncher.launch(intent);
        });
    }

    private void loadProductData() {
        // In a real app, you would load the product data from API
        // For now, we'll just show the form for editing
        showLoading(false);
    }

    private void saveProduct() {
        String name = binding.etProductName.getText().toString().trim();
        String priceText = binding.etProductPrice.getText().toString().trim();
        String stockText = binding.etProductStock.getText().toString().trim();
        String imageUrl = binding.etImageUrl.getText().toString().trim();

        if (!validateInput(name, priceText, stockText)) {
            return;
        }

        double price = Double.parseDouble(priceText);
        int stock = Integer.parseInt(stockText);

        Product product = new Product(name, price, stock, imageUrl.isEmpty() ? null : imageUrl);
        
        showLoading(true);

        String authHeader = prefsManager.getAuthorizationHeader();

        if (isEditMode) {
            // Update existing product
            ApiClient.getApiService().updateProduct(authHeader, ApiClient.API_KEY, "eq." + productId, product)
                    .enqueue(new Callback<Product>() {
                        @Override
                        public void onResponse(Call<Product> call, Response<Product> response) {
                            showLoading(false);
                            
                            if (response.isSuccessful()) {
                                Toast.makeText(AddProductActivity.this, "Produk berhasil diupdate", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddProductActivity.this, "Gagal mengupdate produk", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Product> call, Throwable t) {
                            showLoading(false);
                            Toast.makeText(AddProductActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Create new product
            ApiClient.getApiService().createProduct(authHeader, ApiClient.API_KEY, product)
                    .enqueue(new Callback<Product>() {
                        @Override
                        public void onResponse(Call<Product> call, Response<Product> response) {
                            showLoading(false);
                            
                            if (response.isSuccessful()) {
                                Toast.makeText(AddProductActivity.this, "Produk berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddProductActivity.this, "Gagal menambahkan produk", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Product> call, Throwable t) {
                            showLoading(false);
                            Toast.makeText(AddProductActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private boolean validateInput(String name, String priceText, String stockText) {
        if (name.isEmpty()) {
            binding.etProductName.setError("Nama produk tidak boleh kosong");
            binding.etProductName.requestFocus();
            return false;
        }

        if (priceText.isEmpty()) {
            binding.etProductPrice.setError("Harga tidak boleh kosong");
            binding.etProductPrice.requestFocus();
            return false;
        }

        try {
            double price = Double.parseDouble(priceText);
            if (price <= 0) {
                binding.etProductPrice.setError("Harga harus lebih dari 0");
                binding.etProductPrice.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            binding.etProductPrice.setError("Format harga tidak valid");
            binding.etProductPrice.requestFocus();
            return false;
        }

        if (stockText.isEmpty()) {
            binding.etProductStock.setError("Stok tidak boleh kosong");
            binding.etProductStock.requestFocus();
            return false;
        }

        try {
            int stock = Integer.parseInt(stockText);
            if (stock < 0) {
                binding.etProductStock.setError("Stok tidak boleh negatif");
                binding.etProductStock.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            binding.etProductStock.setError("Format stok tidak valid");
            binding.etProductStock.requestFocus();
            return false;
        }

        return true;
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnSave.setEnabled(!isLoading);
        binding.etProductName.setEnabled(!isLoading);
        binding.etProductPrice.setEnabled(!isLoading);
        binding.etProductStock.setEnabled(!isLoading);
        binding.etImageUrl.setEnabled(!isLoading);
        binding.btnPickImage.setEnabled(!isLoading);
    }
}

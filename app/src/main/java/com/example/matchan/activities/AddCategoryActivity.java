package com.example.matchan.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.ActivityAddCategoryBinding;
import com.example.matchan.models.Category;
import com.example.matchan.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddCategoryActivity extends AppCompatActivity {
    private ActivityAddCategoryBinding binding;
    private SharedPrefsManager prefsManager;
    private String categoryId;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        
        // Check if editing existing category
        categoryId = getIntent().getStringExtra("category_id");
        isEditMode = categoryId != null;
        
        setupUI();
        setupClickListeners();
        
        if (isEditMode) {
            loadCategoryData();
        }
    }

    private void setupUI() {
        setTitle(isEditMode ? "Edit Kategori" : "Tambah Kategori");
        binding.btnSave.setText(isEditMode ? "Update" : "Simpan");
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSave.setOnClickListener(v -> saveCategory());
    }

    private void loadCategoryData() {
        // In a real app, you would load the category data from API
        // For now, we'll just show the form for editing
        showLoading(false);
    }

    private void saveCategory() {
        String name = binding.etCategoryName.getText().toString().trim();
        String description = binding.etCategoryDescription.getText().toString().trim();

        if (!validateInput(name)) {
            return;
        }

        Category category = new Category(name, description.isEmpty() ? null : description);
        
        showLoading(true);

        String authHeader = prefsManager.getAuthorizationHeader();

        if (isEditMode) {
            // Update existing category
            ApiClient.getApiService().updateCategory(authHeader, ApiClient.API_KEY, categoryId, category)
                    .enqueue(new Callback<Category>() {
                        @Override
                        public void onResponse(Call<Category> call, Response<Category> response) {
                            showLoading(false);
                            
                            if (response.isSuccessful()) {
                                Toast.makeText(AddCategoryActivity.this, "Kategori berhasil diupdate", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddCategoryActivity.this, "Gagal mengupdate kategori", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Category> call, Throwable t) {
                            showLoading(false);
                            Toast.makeText(AddCategoryActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Create new category
            ApiClient.getApiService().createCategory(authHeader, ApiClient.API_KEY, category)
                    .enqueue(new Callback<Category>() {
                        @Override
                        public void onResponse(Call<Category> call, Response<Category> response) {
                            showLoading(false);
                            
                            if (response.isSuccessful()) {
                                Toast.makeText(AddCategoryActivity.this, "Kategori berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddCategoryActivity.this, "Gagal menambahkan kategori", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Category> call, Throwable t) {
                            showLoading(false);
                            Toast.makeText(AddCategoryActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private boolean validateInput(String name) {
        if (name.isEmpty()) {
            binding.etCategoryName.setError("Nama kategori tidak boleh kosong");
            binding.etCategoryName.requestFocus();
            return false;
        }

        return true;
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnSave.setEnabled(!isLoading);
        binding.etCategoryName.setEnabled(!isLoading);
        binding.etCategoryDescription.setEnabled(!isLoading);
    }
}

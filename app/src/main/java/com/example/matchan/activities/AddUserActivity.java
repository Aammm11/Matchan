package com.example.matchan.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.matchan.R;
import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.ActivityAddUserBinding;
import com.example.matchan.models.User;
import com.example.matchan.models.UserRole;
import com.example.matchan.utils.SharedPrefsManager;
import com.example.matchan.utils.Utils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddUserActivity extends AppCompatActivity {
    private ActivityAddUserBinding binding;
    private SharedPrefsManager prefsManager;
    private String userId;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddUserBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        
        // Check if editing existing user
        userId = getIntent().getStringExtra("user_id");
        isEditMode = userId != null;
        
        setupUI();
        setupRoleSpinner();
        setupClickListeners();
        
        if (isEditMode) {
            loadUserData();
        }
    }

    private void setupUI() {
        setTitle(isEditMode ? "Edit User" : "Tambah User");
        binding.btnSave.setText(isEditMode ? "Update" : "Simpan");
        
        // Hide password fields in edit mode
        if (isEditMode) {
            binding.tilPassword.setVisibility(View.GONE);
            binding.tilConfirmPassword.setVisibility(View.GONE);
        }
    }

    private void setupRoleSpinner() {
        UserRole[] roles = UserRole.values();
        String[] roleNames = new String[roles.length];
        
        for (int i = 0; i < roles.length; i++) {
            roleNames[i] = roles[i].getDisplayName();
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, roleNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerRole.setAdapter(adapter);
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSave.setOnClickListener(v -> saveUser());
    }

    private void loadUserData() {
        // In a real app, you would load the user data from API
        // For now, we'll just show the form for editing
        showLoading(false);
    }

    private void saveUser() {
        String email = binding.etEmail.getText().toString().trim();
        String fullName = binding.etFullName.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();
        
        UserRole selectedRole = UserRole.values()[binding.spinnerRole.getSelectedItemPosition()];

        if (!validateInput(email, fullName, password, confirmPassword)) {
            return;
        }

        User user = new User(email, fullName, selectedRole);
        
        showLoading(true);

        String authHeader = prefsManager.getAuthorizationHeader();

        if (isEditMode) {
            // Update existing user
            ApiClient.getApiService().updateUser(authHeader, ApiClient.API_KEY, userId, user)
                    .enqueue(new Callback<User>() {
                        @Override
                        public void onResponse(Call<User> call, Response<User> response) {
                            showLoading(false);
                            
                            if (response.isSuccessful()) {
                                Toast.makeText(AddUserActivity.this, "User berhasil diupdate", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddUserActivity.this, "Gagal mengupdate user", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<User> call, Throwable t) {
                            showLoading(false);
                            Toast.makeText(AddUserActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Create new user
            ApiClient.getApiService().createUser(authHeader, ApiClient.API_KEY, user)
                    .enqueue(new Callback<User>() {
                        @Override
                        public void onResponse(Call<User> call, Response<User> response) {
                            showLoading(false);
                            
                            if (response.isSuccessful()) {
                                Toast.makeText(AddUserActivity.this, "User berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(AddUserActivity.this, "Gagal menambahkan user", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<User> call, Throwable t) {
                            showLoading(false);
                            Toast.makeText(AddUserActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private boolean validateInput(String email, String fullName, String password, String confirmPassword) {
        if (email.isEmpty()) {
            binding.etEmail.setError("Email tidak boleh kosong");
            binding.etEmail.requestFocus();
            return false;
        }

        if (!Utils.isValidEmail(email)) {
            binding.etEmail.setError("Format email tidak valid");
            binding.etEmail.requestFocus();
            return false;
        }

        if (fullName.isEmpty()) {
            binding.etFullName.setError("Nama lengkap tidak boleh kosong");
            binding.etFullName.requestFocus();
            return false;
        }

        if (!isEditMode) {
            if (password.isEmpty()) {
                binding.etPassword.setError("Password tidak boleh kosong");
                binding.etPassword.requestFocus();
                return false;
            }

            if (!Utils.isValidPassword(password)) {
                binding.etPassword.setError("Password minimal 6 karakter");
                binding.etPassword.requestFocus();
                return false;
            }

            if (confirmPassword.isEmpty()) {
                binding.etConfirmPassword.setError("Konfirmasi password tidak boleh kosong");
                binding.etConfirmPassword.requestFocus();
                return false;
            }

            if (!password.equals(confirmPassword)) {
                binding.etConfirmPassword.setError("Password tidak sama");
                binding.etConfirmPassword.requestFocus();
                return false;
            }
        }

        return true;
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnSave.setEnabled(!isLoading);
        binding.etEmail.setEnabled(!isLoading);
        binding.etFullName.setEnabled(!isLoading);
        binding.etPassword.setEnabled(!isLoading);
        binding.etConfirmPassword.setEnabled(!isLoading);
        binding.spinnerRole.setEnabled(!isLoading);
    }
}

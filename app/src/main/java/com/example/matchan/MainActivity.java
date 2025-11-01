package com.example.matchan;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.matchan.activities.LoginActivity;
import com.example.matchan.databinding.ActivityMainBinding;
import com.example.matchan.fragments.DashboardFragment;
import com.example.matchan.fragments.HistoryFragment;
import com.example.matchan.fragments.ProductsFragment;
import com.example.matchan.fragments.ProfileFragment;
import com.example.matchan.fragments.TransactionFragment;
import com.example.matchan.utils.SharedPrefsManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);

        // Check if user is logged in
        if (!prefsManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }

        setupBottomNavigation();
        
        // Load default fragment: Dashboard
        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }
    }

    private void setupBottomNavigation() {
        try {
            // Setup unified full-access menu (single user with all features)
            setupUnifiedMenu();
            
            binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                selectedFragment = new DashboardFragment();
            } else if (itemId == R.id.nav_transaction) {
                selectedFragment = new TransactionFragment();
            } else if (itemId == R.id.nav_history) {
                selectedFragment = new HistoryFragment();
            } else if (itemId == R.id.nav_products) {
                selectedFragment = new ProductsFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }
            
            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }
            
            return true;
        });
        
        // Ensure default selection is set so menu becomes visible and Dashboard loads
        binding.bottomNavigation.setSelectedItemId(R.id.nav_dashboard);
        } catch (Exception e) {
            // Handle any errors gracefully
            e.printStackTrace();
            // If there's an error, logout and return to login
            prefsManager.clearSession();
            navigateToLogin();
        }
    }

    private void setupUnifiedMenu() {
        binding.bottomNavigation.getMenu().clear();
        
        // Dashboard
        binding.bottomNavigation.getMenu().add(0, R.id.nav_dashboard, 0, "Beranda")
                .setIcon(R.drawable.ic_dashboard);
        
        // Transaction
        binding.bottomNavigation.getMenu().add(0, R.id.nav_transaction, 0, "Transaksi")
                .setIcon(R.drawable.ic_shopping_cart);
        
        // Always add History
        binding.bottomNavigation.getMenu().add(0, R.id.nav_history, 2, "Riwayat")
                .setIcon(R.drawable.ic_history);
        
        // Always add Products (to add/manage products)
        binding.bottomNavigation.getMenu().add(0, R.id.nav_products, 3, "Produk")
                .setIcon(R.drawable.ic_products);
        
        // Profile
        binding.bottomNavigation.getMenu().add(0, R.id.nav_profile, 4, "Profile")
                .setIcon(R.drawable.ic_person);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
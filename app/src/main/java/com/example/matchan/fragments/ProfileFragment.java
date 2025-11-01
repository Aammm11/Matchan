package com.example.matchan.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.matchan.activities.LoginActivity;
import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.FragmentProfileBinding;
import com.example.matchan.models.UserRole;
import com.example.matchan.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private SharedPrefsManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        prefsManager = new SharedPrefsManager(requireContext());
        
        setupUserInfo();
        setupClickListeners();
    }

    private void setupUserInfo() {
        String userEmail = prefsManager.getUserEmail();
        String userFullName = prefsManager.getUserFullName();
        UserRole userRole = UserRole.fromValue(prefsManager.getUserRole());
        
        binding.tvUserEmail.setText(userEmail != null ? userEmail : "Email tidak tersedia");
        binding.tvUserRole.setText("Role: " + userRole.getDisplayName());
        
        // Set welcome message with name if available
        String welcomeMessage = userFullName != null ? 
            "Selamat datang, " + userFullName + "!" : 
            "Selamat datang di Matchan POS!";
        binding.tvWelcome.setText(welcomeMessage);
    }

    private void setupClickListeners() {
        binding.btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya", (dialog, which) -> performLogout())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void performLogout() {
        String authHeader = prefsManager.getAuthorizationHeader();
        
        if (authHeader != null) {
            ApiClient.getApiService().signOut(authHeader).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    // Clear session regardless of response
                    clearSessionAndNavigate();
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    // Clear session even if logout API fails
                    clearSessionAndNavigate();
                }
            });
        } else {
            clearSessionAndNavigate();
        }
    }

    private void clearSessionAndNavigate() {
        prefsManager.clearSession();
        Toast.makeText(getContext(), "Berhasil logout", Toast.LENGTH_SHORT).show();
        
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

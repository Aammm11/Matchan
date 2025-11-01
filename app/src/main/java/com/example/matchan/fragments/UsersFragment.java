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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.matchan.activities.AddUserActivity;
import com.example.matchan.adapters.UserAdapter;
import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.FragmentUsersBinding;
import com.example.matchan.models.User;
import com.example.matchan.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsersFragment extends Fragment {
    private FragmentUsersBinding binding;
    private UserAdapter adapter;
    private List<User> userList;
    private SharedPrefsManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentUsersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        prefsManager = new SharedPrefsManager(requireContext());
        userList = new ArrayList<>();
        
        setupRecyclerView();
        setupClickListeners();
        loadUsers();
    }

    private void setupRecyclerView() {
        adapter = new UserAdapter(userList, new UserAdapter.OnUserClickListener() {
            @Override
            public void onEditClick(User user) {
                Intent intent = new Intent(getActivity(), AddUserActivity.class);
                intent.putExtra("user_id", user.getId());
                startActivity(intent);
            }

            @Override
            public void onToggleActiveClick(User user) {
                toggleUserStatus(user);
            }

            @Override
            public void onDeleteClick(User user) {
                deleteUser(user);
            }
        });
        
        binding.recyclerViewUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewUsers.setAdapter(adapter);
    }

    private void setupClickListeners() {
        binding.fabAddUser.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddUserActivity.class);
            startActivity(intent);
        });

        binding.swipeRefreshLayout.setOnRefreshListener(this::loadUsers);
    }

    private void loadUsers() {
        binding.swipeRefreshLayout.setRefreshing(true);
        
        String authHeader = prefsManager.getAuthorizationHeader();
        
        ApiClient.getApiService().getUsers(authHeader, ApiClient.API_KEY)
                .enqueue(new Callback<List<User>>() {
                    @Override
                    public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            userList.clear();
                            userList.addAll(response.body());
                            adapter.notifyDataSetChanged();
                            
                            binding.tvEmptyState.setVisibility(userList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(getContext(), "Gagal memuat users", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<User>> call, Throwable t) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void toggleUserStatus(User user) {
        user.setActive(!user.isActive());
        
        String authHeader = prefsManager.getAuthorizationHeader();
        
        ApiClient.getApiService().updateUser(authHeader, ApiClient.API_KEY, user.getId(), user)
                .enqueue(new Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, Response<User> response) {
                        if (response.isSuccessful()) {
                            adapter.notifyDataSetChanged();
                            String status = user.isActive() ? "diaktifkan" : "dinonaktifkan";
                            Toast.makeText(getContext(), "User berhasil " + status, Toast.LENGTH_SHORT).show();
                        } else {
                            // Revert the change
                            user.setActive(!user.isActive());
                            adapter.notifyDataSetChanged();
                            Toast.makeText(getContext(), "Gagal mengubah status user", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        // Revert the change
                        user.setActive(!user.isActive());
                        adapter.notifyDataSetChanged();
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteUser(User user) {
        String authHeader = prefsManager.getAuthorizationHeader();
        
        ApiClient.getApiService().deleteUser(authHeader, ApiClient.API_KEY, user.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            userList.remove(user);
                            adapter.notifyDataSetChanged();
                            Toast.makeText(getContext(), "User berhasil dihapus", Toast.LENGTH_SHORT).show();
                            
                            binding.tvEmptyState.setVisibility(userList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(getContext(), "Gagal menghapus user", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUsers();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

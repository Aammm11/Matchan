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

import com.example.matchan.activities.AddCategoryActivity;
import com.example.matchan.adapters.CategoryAdapter;
import com.example.matchan.api.ApiClient;
import com.example.matchan.databinding.FragmentCategoriesBinding;
import com.example.matchan.models.Category;
import com.example.matchan.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriesFragment extends Fragment {
    private FragmentCategoriesBinding binding;
    private CategoryAdapter adapter;
    private List<Category> categoryList;
    private SharedPrefsManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        prefsManager = new SharedPrefsManager(requireContext());
        categoryList = new ArrayList<>();
        
        setupRecyclerView();
        setupClickListeners();
        loadCategories();
    }

    private void setupRecyclerView() {
        adapter = new CategoryAdapter(categoryList, new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onEditClick(Category category) {
                Intent intent = new Intent(getActivity(), AddCategoryActivity.class);
                intent.putExtra("category_id", category.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Category category) {
                deleteCategory(category);
            }
        });
        
        binding.recyclerViewCategories.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewCategories.setAdapter(adapter);
    }

    private void setupClickListeners() {
        // Disable add category feature
        binding.fabAddCategory.setVisibility(View.GONE);

        binding.swipeRefreshLayout.setOnRefreshListener(this::loadCategories);
    }

    private void loadCategories() {
        binding.swipeRefreshLayout.setRefreshing(true);
        
        String authHeader = prefsManager.getAuthorizationHeader();
        
        ApiClient.getApiService().getCategories(authHeader, ApiClient.API_KEY)
                .enqueue(new Callback<List<Category>>() {
                    @Override
                    public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            categoryList.clear();
                            categoryList.addAll(response.body());
                            adapter.notifyDataSetChanged();
                            
                            binding.tvEmptyState.setVisibility(categoryList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(getContext(), "Gagal memuat kategori", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Category>> call, Throwable t) {
                        binding.swipeRefreshLayout.setRefreshing(false);
                        Toast.makeText(getContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteCategory(Category category) {
        String authHeader = prefsManager.getAuthorizationHeader();
        
        ApiClient.getApiService().deleteCategory(authHeader, ApiClient.API_KEY, category.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            categoryList.remove(category);
                            adapter.notifyDataSetChanged();
                            Toast.makeText(getContext(), "Kategori berhasil dihapus", Toast.LENGTH_SHORT).show();
                            
                            binding.tvEmptyState.setVisibility(categoryList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(getContext(), "Gagal menghapus kategori", Toast.LENGTH_SHORT).show();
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
        loadCategories();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

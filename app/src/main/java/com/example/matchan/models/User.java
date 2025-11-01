package com.example.matchan.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private String id;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("role")
    private String roleValue;
    
    @SerializedName("full_name")
    private String fullName;
    
    @SerializedName("is_active")
    private boolean isActive = true;
    
    @SerializedName("created_at")
    private String createdAt;

    // For authentication
    private String accessToken;
    private String refreshToken;
    
    // Local role object
    private transient UserRole role;

    // Constructors
    public User() {}

    public User(String email) {
        this.email = email;
        this.role = UserRole.CASHIER; // Default role
        this.roleValue = UserRole.CASHIER.getValue();
    }

    public User(String email, String fullName, UserRole role) {
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.roleValue = role.getValue();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRoleValue() {
        return roleValue;
    }

    public void setRoleValue(String roleValue) {
        this.roleValue = roleValue;
        this.role = UserRole.fromValue(roleValue);
    }

    public UserRole getRole() {
        if (role == null && roleValue != null) {
            role = UserRole.fromValue(roleValue);
        }
        return role != null ? role : UserRole.CASHIER;
    }

    public void setRole(UserRole role) {
        this.role = role;
        this.roleValue = role.getValue();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    // Permission helper methods
    public boolean canManageProducts() {
        return getRole().canManageProducts();
    }

    public boolean canManageCategories() {
        return getRole().canManageCategories();
    }

    public boolean canManageUsers() {
        return getRole().canManageUsers();
    }

    public boolean canViewReports() {
        return getRole().canViewReports();
    }
}

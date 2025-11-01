package com.example.matchan.models;

public enum UserRole {
    CASHIER("cashier", "Kasir"),
    MANAGER("manager", "Manager"), 
    SUPER_ADMIN("super_admin", "Super Admin");

    private final String value;
    private final String displayName;

    UserRole(String value, String displayName) {
        this.value = value;
        this.displayName = displayName;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static UserRole fromValue(String value) {
        for (UserRole role : UserRole.values()) {
            if (role.getValue().equals(value)) {
                return role;
            }
        }
        return CASHIER; // Default role
    }

    // Permission checks
    public boolean canManageProducts() {
        return this == MANAGER || this == SUPER_ADMIN;
    }

    public boolean canManageCategories() {
        return this == MANAGER || this == SUPER_ADMIN;
    }

    public boolean canManageUsers() {
        return this == SUPER_ADMIN;
    }

    public boolean canViewReports() {
        return this == SUPER_ADMIN;
    }

    public boolean canProcessTransactions() {
        return true; // All roles can process transactions
    }

    public boolean canViewHistory() {
        return true; // All roles can view transaction history
    }
}

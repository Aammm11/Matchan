package com.example.matchan.models;

import com.google.gson.annotations.SerializedName;

public class OrdersRevenueAggregate {
    @SerializedName("total_revenue")
    private double subtotalSum;

    public double getSubtotalSum() {
        return subtotalSum;
    }
}

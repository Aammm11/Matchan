package com.example.matchan.models;

import com.google.gson.annotations.SerializedName;

public class TopProductAggregate {
    @SerializedName("product_id")
    private String productId;

    @SerializedName("qty.sum")
    private double qtySum;

    @SerializedName("product")
    private Product product;

    public String getProductId() {
        return productId;
    }

    public double getQtySum() {
        return qtySum;
    }

    public Product getProduct() {
        return product;
    }
}

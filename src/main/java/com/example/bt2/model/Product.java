package com.example.bt2.model;

public class Product {

    private final String id;
    private int stockQuantity;

    public Product(String id, int stockQuantity) {
        this.id = id;
        this.stockQuantity = stockQuantity;
    }

    public String getId() {
        return id;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
}

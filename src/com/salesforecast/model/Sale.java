package com.salesforecast.model;

import java.time.LocalDate;

public class Sale {
    private int saleId;
    private int customerId;
    private String productName;
    private String category;
    private double amount;
    private int quantity;
    private LocalDate saleDate;
    private String region;

    public Sale(int saleId, int customerId, String productName, String category,
                double amount, int quantity, LocalDate saleDate, String region) {
        this.saleId = saleId;
        this.customerId = customerId;
        this.productName = productName;
        this.category = category;
        this.amount = amount;
        this.quantity = quantity;
        this.saleDate = saleDate;
        this.region = region;
    }

    public int getSaleId() { return saleId; }
    public int getCustomerId() { return customerId; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public int getQuantity() { return quantity; }
    public LocalDate getSaleDate() { return saleDate; }
    public String getRegion() { return region; }

    @Override
    public String toString() {
        return String.format("Sale[ID=%d, Product=%s, Category=%s, Amount=%.2f, Qty=%d, Date=%s, Region=%s]",
                saleId, productName, category, amount, quantity, saleDate, region);
    }
}

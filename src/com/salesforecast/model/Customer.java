package com.salesforecast.model;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private int customerId;
    private String name;
    private String email;
    private String phone;
    private String region;
    private String segment; // Premium, Regular, New
    private List<Sale> purchaseHistory;

    public Customer(int customerId, String name, String email, String phone, String region, String segment) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.region = region;
        this.segment = segment;
        this.purchaseHistory = new ArrayList<>();
    }

    public void addPurchase(Sale sale) { purchaseHistory.add(sale); }

    public double getTotalRevenue() {
        return purchaseHistory.stream().mapToDouble(Sale::getAmount).sum();
    }

    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRegion() { return region; }
    public String getSegment() { return segment; }
    public void setSegment(String segment) { this.segment = segment; }
    public List<Sale> getPurchaseHistory() { return purchaseHistory; }

    @Override
    public String toString() {
        return String.format("Customer[ID=%d, Name=%s, Region=%s, Segment=%s, TotalRevenue=%.2f]",
                customerId, name, region, segment, getTotalRevenue());
    }
}

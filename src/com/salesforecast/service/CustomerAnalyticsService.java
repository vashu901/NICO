package com.salesforecast.service;

import com.salesforecast.model.Customer;
import com.salesforecast.model.Sale;
import com.salesforecast.util.DataStore;
import com.salesforecast.util.DatabaseManager;

import java.util.*;
import java.util.stream.Collectors;

public class CustomerAnalyticsService {

    // RFM Segmentation: Recency, Frequency, Monetary — persists to DB
    public void updateCustomerSegments() {
        for (Customer c : DataStore.getCustomers()) {
            double revenue = c.getTotalRevenue();
            int frequency = c.getPurchaseHistory().size();
            String seg;
            if (revenue > 100000 || frequency >= 5) seg = "Premium";
            else if (revenue > 20000 || frequency >= 2) seg = "Regular";
            else seg = "New";
            c.setSegment(seg);
            DatabaseManager.updateCustomerSegment(c.getCustomerId(), seg);
        }
    }

    // Customer Lifetime Value (CLV)
    public double calculateCLV(Customer customer) {
        double avgPurchase = customer.getPurchaseHistory().isEmpty() ? 0 :
                customer.getTotalRevenue() / customer.getPurchaseHistory().size();
        int frequency = customer.getPurchaseHistory().size();
        return avgPurchase * frequency * 2; // projected 2x growth factor
    }

    // Churn Risk: customers with no purchase in last 90 days
    public List<Customer> getChurnRiskCustomers() {
        java.time.LocalDate cutoff = java.time.LocalDate.now().minusDays(90);
        return DataStore.getCustomers().stream()
                .filter(c -> c.getPurchaseHistory().isEmpty() ||
                        c.getPurchaseHistory().stream()
                                .map(Sale::getSaleDate)
                                .max(Comparator.naturalOrder())
                                .map(d -> d.isBefore(cutoff))
                                .orElse(true))
                .collect(Collectors.toList());
    }

    // Segment distribution
    public Map<String, Long> getSegmentDistribution() {
        return DataStore.getCustomers().stream()
                .collect(Collectors.groupingBy(Customer::getSegment, Collectors.counting()));
    }

    // Top customers by revenue
    public List<Customer> getTopCustomers(int limit) {
        return DataStore.getCustomers().stream()
                .sorted(Comparator.comparingDouble(Customer::getTotalRevenue).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Region-wise customer count
    public Map<String, Long> getCustomersByRegion() {
        return DataStore.getCustomers().stream()
                .collect(Collectors.groupingBy(Customer::getRegion, Collectors.counting()));
    }

    // Average order value
    public double getAverageOrderValue() {
        return DataStore.getSales().stream()
                .mapToDouble(Sale::getAmount)
                .average()
                .orElse(0);
    }
}

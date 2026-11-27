package com.salesforecast.service;

import com.salesforecast.model.Customer;
import com.salesforecast.model.Sale;
import com.salesforecast.util.DataStore;
import com.salesforecast.util.DatabaseManager;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class SalesService {

    public Sale recordSale(int customerId, String product, String category,
                           double amount, int qty, String region) {
        Sale sale = new Sale(0, customerId, product, category, amount, qty, LocalDate.now(), region);
        DatabaseManager.insertSale(sale);
        return sale;
    }

    public Customer addCustomer(String name, String email, String phone, String region) {
        Customer c = new Customer(DatabaseManager.getNextCustomerId(), name, email, phone, region, "New");
        DatabaseManager.insertCustomer(c);
        return c;
    }

    public List<Sale> getSalesByRegion(String region) {
        return DatabaseManager.loadSalesByRegion(region);
    }

    public List<Sale> getSalesByCategory(String category) {
        return DatabaseManager.loadSalesByCategory(category);
    }

    public double getTotalRevenue() {
        return DatabaseManager.getTotalRevenue();
    }

    public List<Customer> searchCustomer(String name) {
        return DataStore.getCustomers().stream()
                .filter(c -> c.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Sale> getAllSales()         { return DataStore.getSales(); }
    public List<Customer> getAllCustomers() { return DataStore.getCustomers(); }
}

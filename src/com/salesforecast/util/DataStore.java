package com.salesforecast.util;

import com.salesforecast.model.Customer;
import com.salesforecast.model.Product;
import com.salesforecast.model.Sale;

import java.time.LocalDate;
import java.util.List;

public class DataStore {

    static {
        DatabaseManager.initSchema();
        if (!DatabaseManager.isSeeded()) seedDatabase();
        // Link purchases to customer objects in memory
        List<Customer> customers = DatabaseManager.loadCustomers();
        List<Sale> sales = DatabaseManager.loadSales();
        for (Sale s : sales)
            customers.stream().filter(c -> c.getCustomerId() == s.getCustomerId())
                    .findFirst().ifPresent(c -> c.addPurchase(s));
    }

    private static void seedDatabase() {
        // Products
        Object[][] products = {
            {1,"Laptop Pro","Electronics",75000.0,50},
            {2,"Wireless Mouse","Electronics",1500.0,200},
            {3,"Office Chair","Furniture",12000.0,30},
            {4,"Desk Lamp","Furniture",2500.0,100},
            {5,"Notebook Pack","Stationery",300.0,500},
            {6,"Headphones","Electronics",8000.0,75},
            {7,"Keyboard","Electronics",3500.0,120},
            {8,"Monitor 24\"","Electronics",18000.0,40}
        };
        for (Object[] p : products)
            DatabaseManager.insertProduct(new Product((int)p[0],(String)p[1],(String)p[2],(double)p[3],(int)p[4]));

        // Customers
        Object[][] customers = {
            {1,"Rahul Sharma","rahul@email.com","9876543210","North","Premium"},
            {2,"Priya Singh","priya@email.com","9876543211","South","Regular"},
            {3,"Amit Kumar","amit@email.com","9876543212","East","New"},
            {4,"Sneha Patel","sneha@email.com","9876543213","West","Premium"},
            {5,"Vikram Rao","vikram@email.com","9876543214","North","Regular"},
            {6,"Anjali Mehta","anjali@email.com","9876543215","South","New"},
            {7,"Rohan Gupta","rohan@email.com","9876543216","East","Premium"},
            {8,"Kavya Nair","kavya@email.com","9876543217","West","Regular"}
        };
        for (Object[] c : customers)
            DatabaseManager.insertCustomer(new Customer((int)c[0],(String)c[1],(String)c[2],(String)c[3],(String)c[4],(String)c[5]));

        // Sales
        String[][] sales = {
            {"1","Laptop Pro","Electronics","75000","1","2024-07-15","North"},
            {"2","Wireless Mouse","Electronics","1500","3","2024-07-18","South"},
            {"3","Office Chair","Furniture","12000","2","2024-07-20","East"},
            {"4","Headphones","Electronics","8000","1","2024-07-25","West"},
            {"1","Monitor 24\"","Electronics","18000","1","2024-08-02","North"},
            {"5","Keyboard","Electronics","3500","2","2024-08-10","North"},
            {"2","Laptop Pro","Electronics","75000","1","2024-08-15","South"},
            {"6","Desk Lamp","Furniture","2500","3","2024-08-20","South"},
            {"3","Notebook Pack","Stationery","300","10","2024-08-22","East"},
            {"7","Wireless Mouse","Electronics","1500","5","2024-09-01","East"},
            {"4","Laptop Pro","Electronics","75000","2","2024-09-05","West"},
            {"8","Office Chair","Furniture","12000","1","2024-09-10","West"},
            {"1","Headphones","Electronics","8000","2","2024-09-15","North"},
            {"5","Monitor 24\"","Electronics","18000","1","2024-09-20","North"},
            {"2","Keyboard","Electronics","3500","3","2024-09-25","South"},
            {"6","Laptop Pro","Electronics","75000","1","2024-10-01","South"},
            {"3","Desk Lamp","Furniture","2500","2","2024-10-05","East"},
            {"7","Notebook Pack","Stationery","300","20","2024-10-10","East"},
            {"4","Wireless Mouse","Electronics","1500","4","2024-10-15","West"},
            {"8","Headphones","Electronics","8000","1","2024-10-20","West"},
            {"1","Laptop Pro","Electronics","75000","1","2024-11-01","North"},
            {"2","Office Chair","Furniture","12000","1","2024-11-05","South"},
            {"5","Monitor 24\"","Electronics","18000","2","2024-11-10","North"},
            {"3","Keyboard","Electronics","3500","1","2024-11-15","East"},
            {"6","Wireless Mouse","Electronics","1500","6","2024-11-20","South"},
            {"7","Laptop Pro","Electronics","75000","1","2024-11-25","East"},
            {"4","Desk Lamp","Furniture","2500","4","2024-12-01","West"},
            {"8","Notebook Pack","Stationery","300","15","2024-12-05","West"},
            {"1","Headphones","Electronics","8000","3","2024-12-10","North"},
            {"2","Laptop Pro","Electronics","75000","1","2024-12-15","South"},
            {"5","Keyboard","Electronics","3500","2","2024-12-20","North"},
            {"3","Monitor 24\"","Electronics","18000","1","2024-12-22","East"}
        };
        for (String[] row : sales)
            DatabaseManager.insertSale(new Sale(0, Integer.parseInt(row[0]), row[1], row[2],
                    Double.parseDouble(row[3]), Integer.parseInt(row[4]),
                    LocalDate.parse(row[5]), row[6]));
    }

    public static List<Customer> getCustomers() {
        List<Customer> customers = DatabaseManager.loadCustomers();
        List<Sale> sales = DatabaseManager.loadSales();
        for (Sale s : sales)
            customers.stream().filter(c -> c.getCustomerId() == s.getCustomerId())
                    .findFirst().ifPresent(c -> c.addPurchase(s));
        return customers;
    }

    public static List<Sale> getSales()       { return DatabaseManager.loadSales(); }
    public static List<Product> getProducts() { return DatabaseManager.loadProducts(); }

    public static void addCustomer(Customer c) { DatabaseManager.insertCustomer(c); }
    public static void addSale(Sale s)         { DatabaseManager.insertSale(s); }

    public static int nextSaleId()     { return DatabaseManager.getNextSaleId(); }
    public static int nextCustomerId() { return DatabaseManager.getNextCustomerId(); }
}

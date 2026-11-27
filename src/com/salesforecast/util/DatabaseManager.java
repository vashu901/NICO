package com.salesforecast.util;

import com.salesforecast.model.Customer;
import com.salesforecast.model.Product;
import com.salesforecast.model.Sale;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:salesforecast.db";
    private static Connection conn;

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            try { Class.forName("org.sqlite.JDBC"); }
            catch (ClassNotFoundException e) { throw new SQLException("SQLite JDBC driver not found", e); }
            conn = DriverManager.getConnection(DB_URL);
            conn.createStatement().execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void initSchema() {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS products (" +
            "  product_id INTEGER PRIMARY KEY, name TEXT NOT NULL," +
            "  category TEXT NOT NULL, price REAL NOT NULL, stock INTEGER NOT NULL)",

            "CREATE TABLE IF NOT EXISTS customers (" +
            "  customer_id INTEGER PRIMARY KEY, name TEXT NOT NULL," +
            "  email TEXT NOT NULL, phone TEXT NOT NULL," +
            "  region TEXT NOT NULL, segment TEXT NOT NULL DEFAULT 'New')",

            "CREATE TABLE IF NOT EXISTS sales (" +
            "  sale_id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  customer_id INTEGER NOT NULL, product_name TEXT NOT NULL," +
            "  category TEXT NOT NULL, amount REAL NOT NULL," +
            "  quantity INTEGER NOT NULL, sale_date TEXT NOT NULL," +
            "  region TEXT NOT NULL," +
            "  FOREIGN KEY (customer_id) REFERENCES customers(customer_id))",

            "CREATE INDEX IF NOT EXISTS idx_sales_region   ON sales(region)",
            "CREATE INDEX IF NOT EXISTS idx_sales_category ON sales(category)",
            "CREATE INDEX IF NOT EXISTS idx_sales_date     ON sales(sale_date)",

            "CREATE VIEW IF NOT EXISTS monthly_sales AS " +
            "  SELECT strftime('%Y-%m', sale_date) AS month," +
            "  SUM(amount) AS total_revenue, COUNT(*) AS num_transactions" +
            "  FROM sales GROUP BY month ORDER BY month",

            "CREATE VIEW IF NOT EXISTS customer_revenue AS " +
            "  SELECT c.customer_id, c.name, c.region, c.segment," +
            "  COALESCE(SUM(s.amount),0) AS total_revenue, COUNT(s.sale_id) AS purchase_count" +
            "  FROM customers c LEFT JOIN sales s ON c.customer_id=s.customer_id" +
            "  GROUP BY c.customer_id"
        };
        try (Statement st = getConnection().createStatement()) {
            for (String sql : ddl) st.execute(sql);
        } catch (SQLException e) {
            System.err.println("[DB] Schema init error: " + e.getMessage());
        }
    }

    public static boolean isSeeded() {
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM sales")) {
            return rs.getInt(1) > 0;
        } catch (SQLException e) { return false; }
    }

    // ── Products ────────────────────────────────────────────────────────────

    public static void insertProduct(Product p) {
        String sql = "INSERT OR IGNORE INTO products VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, p.getProductId()); ps.setString(2, p.getName());
            ps.setString(3, p.getCategory()); ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStock()); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DB] insertProduct: " + e.getMessage()); }
    }

    public static List<Product> loadProducts() {
        List<Product> list = new ArrayList<>();
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM products ORDER BY product_id")) {
            while (rs.next())
                list.add(new Product(rs.getInt("product_id"), rs.getString("name"),
                        rs.getString("category"), rs.getDouble("price"), rs.getInt("stock")));
        } catch (SQLException e) { System.err.println("[DB] loadProducts: " + e.getMessage()); }
        return list;
    }

    // ── Customers ───────────────────────────────────────────────────────────

    public static void insertCustomer(Customer c) {
        String sql = "INSERT OR IGNORE INTO customers VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, c.getCustomerId()); ps.setString(2, c.getName());
            ps.setString(3, c.getEmail()); ps.setString(4, c.getPhone());
            ps.setString(5, c.getRegion()); ps.setString(6, c.getSegment());
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DB] insertCustomer: " + e.getMessage()); }
    }

    public static List<Customer> loadCustomers() {
        List<Customer> list = new ArrayList<>();
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM customers ORDER BY customer_id")) {
            while (rs.next())
                list.add(new Customer(rs.getInt("customer_id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("phone"),
                        rs.getString("region"), rs.getString("segment")));
        } catch (SQLException e) { System.err.println("[DB] loadCustomers: " + e.getMessage()); }
        return list;
    }

    public static void updateCustomerSegment(int customerId, String segment) {
        String sql = "UPDATE customers SET segment=? WHERE customer_id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, segment); ps.setInt(2, customerId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DB] updateSegment: " + e.getMessage()); }
    }

    // ── Sales ───────────────────────────────────────────────────────────────

    public static void insertSale(Sale s) {
        String sql = "INSERT INTO sales(customer_id,product_name,category,amount,quantity,sale_date,region)" +
                     " VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, s.getCustomerId()); ps.setString(2, s.getProductName());
            ps.setString(3, s.getCategory()); ps.setDouble(4, s.getAmount());
            ps.setInt(5, s.getQuantity()); ps.setString(6, s.getSaleDate().toString());
            ps.setString(7, s.getRegion()); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DB] insertSale: " + e.getMessage()); }
    }

    public static List<Sale> loadSales() {
        List<Sale> list = new ArrayList<>();
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM sales ORDER BY sale_date")) {
            while (rs.next())
                list.add(new Sale(rs.getInt("sale_id"), rs.getInt("customer_id"),
                        rs.getString("product_name"), rs.getString("category"),
                        rs.getDouble("amount"), rs.getInt("quantity"),
                        LocalDate.parse(rs.getString("sale_date")), rs.getString("region")));
        } catch (SQLException e) { System.err.println("[DB] loadSales: " + e.getMessage()); }
        return list;
    }

    public static List<Sale> loadSalesByRegion(String region) {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE region=? ORDER BY sale_date";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, region);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new Sale(rs.getInt("sale_id"), rs.getInt("customer_id"),
                        rs.getString("product_name"), rs.getString("category"),
                        rs.getDouble("amount"), rs.getInt("quantity"),
                        LocalDate.parse(rs.getString("sale_date")), rs.getString("region")));
        } catch (SQLException e) { System.err.println("[DB] loadSalesByRegion: " + e.getMessage()); }
        return list;
    }

    public static List<Sale> loadSalesByCategory(String category) {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE category=? ORDER BY sale_date";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new Sale(rs.getInt("sale_id"), rs.getInt("customer_id"),
                        rs.getString("product_name"), rs.getString("category"),
                        rs.getDouble("amount"), rs.getInt("quantity"),
                        LocalDate.parse(rs.getString("sale_date")), rs.getString("region")));
        } catch (SQLException e) { System.err.println("[DB] loadSalesByCategory: " + e.getMessage()); }
        return list;
    }

    public static double getTotalRevenue() {
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(amount),0) FROM sales")) {
            return rs.getDouble(1);
        } catch (SQLException e) { return 0; }
    }

    public static int getNextSaleId() {
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(sale_id),0)+1 FROM sales")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 1; }
    }

    public static int getNextCustomerId() {
        try (Statement st = getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(customer_id),0)+1 FROM customers")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 1; }
    }

    public static void close() {
        try { if (conn != null && !conn.isClosed()) conn.close(); }
        catch (SQLException ignored) {}
    }
}

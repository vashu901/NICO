-- ============================================================
-- Intelligent Sales Forecasting & Customer Analytics System
-- SQLite Database Schema
-- CSIT751 - Core Java | Ajay Rastogi
-- Vashu Satya Prakash & Sarim Raza
-- ============================================================

CREATE TABLE IF NOT EXISTS products (
    product_id   INTEGER PRIMARY KEY,
    name         TEXT    NOT NULL,
    category     TEXT    NOT NULL,
    price        REAL    NOT NULL,
    stock        INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS customers (
    customer_id  INTEGER PRIMARY KEY,
    name         TEXT    NOT NULL,
    email        TEXT    NOT NULL,
    phone        TEXT    NOT NULL,
    region       TEXT    NOT NULL,
    segment      TEXT    NOT NULL DEFAULT 'New'
);

CREATE TABLE IF NOT EXISTS sales (
    sale_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    customer_id  INTEGER NOT NULL,
    product_name TEXT    NOT NULL,
    category     TEXT    NOT NULL,
    amount       REAL    NOT NULL,
    quantity     INTEGER NOT NULL,
    sale_date    TEXT    NOT NULL,
    region       TEXT    NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE INDEX IF NOT EXISTS idx_sales_region   ON sales(region);
CREATE INDEX IF NOT EXISTS idx_sales_category ON sales(category);
CREATE INDEX IF NOT EXISTS idx_sales_date     ON sales(sale_date);
CREATE INDEX IF NOT EXISTS idx_sales_customer ON sales(customer_id);

CREATE VIEW IF NOT EXISTS monthly_sales AS
    SELECT strftime('%Y-%m', sale_date) AS month,
           SUM(amount)                  AS total_revenue,
           COUNT(*)                     AS num_transactions
    FROM   sales
    GROUP  BY month
    ORDER  BY month;

CREATE VIEW IF NOT EXISTS category_sales AS
    SELECT category,
           SUM(amount)  AS total_revenue,
           COUNT(*)     AS num_transactions
    FROM   sales
    GROUP  BY category;

CREATE VIEW IF NOT EXISTS region_sales AS
    SELECT region,
           SUM(amount)  AS total_revenue,
           COUNT(*)     AS num_transactions
    FROM   sales
    GROUP  BY region;

CREATE VIEW IF NOT EXISTS customer_revenue AS
    SELECT c.customer_id,
           c.name,
           c.region,
           c.segment,
           COALESCE(SUM(s.amount), 0) AS total_revenue,
           COUNT(s.sale_id)           AS purchase_count
    FROM   customers c
    LEFT JOIN sales s ON c.customer_id = s.customer_id
    GROUP  BY c.customer_id;

import sqlite3
import os
import pandas as pd
import matplotlib
matplotlib.use("Agg")          # non-interactive backend (no display needed)
import matplotlib.pyplot as plt
import matplotlib.ticker as mticker
from datetime import datetime

DB_PATH     = "salesforecast.db"
REPORT_DIR  = "reports"
CHARTS_DIR  = os.path.join(REPORT_DIR, "charts")

# ── Setup ────────────────────────────────────────────────────────────────────

def connect():
    if not os.path.exists(DB_PATH):
        print(f"[ERROR] Database '{DB_PATH}' not found.")
        print("  Run the Java app first to initialise the database.")
        raise SystemExit(1)
    return sqlite3.connect(DB_PATH)

def ensure_dirs():
    os.makedirs(CHARTS_DIR, exist_ok=True)

# ── Load Data ────────────────────────────────────────────────────────────────

def load_data(conn):
    sales     = pd.read_sql("SELECT * FROM sales",     conn, parse_dates=["sale_date"])
    customers = pd.read_sql("SELECT * FROM customers", conn)
    products  = pd.read_sql("SELECT * FROM products",  conn)
    return sales, customers, products

# ── Analytics ────────────────────────────────────────────────────────────────

def monthly_trend(sales):
    sales["month"] = sales["sale_date"].dt.to_period("M").astype(str)
    return sales.groupby("month")["amount"].sum().reset_index().rename(columns={"amount": "revenue"})

def category_breakdown(sales):
    return sales.groupby("category")["amount"].sum().reset_index().rename(columns={"amount": "revenue"})

def region_breakdown(sales):
    return sales.groupby("region")["amount"].sum().reset_index().rename(columns={"amount": "revenue"})

def top_products(sales, n=5):
    return (sales.groupby("product_name")["amount"].sum()
                 .reset_index().rename(columns={"amount": "revenue"})
                 .sort_values("revenue", ascending=False).head(n))

def rfm_segments(sales, customers):
    today = pd.Timestamp.today()
    rfm = sales.groupby("customer_id").agg(
        recency   = ("sale_date", lambda x: (today - x.max()).days),
        frequency = ("sale_id",   "count"),
        monetary  = ("amount",    "sum")
    ).reset_index()
    rfm = rfm.merge(customers[["customer_id", "name", "region"]], on="customer_id")
    rfm["segment"] = rfm.apply(
        lambda r: "Premium" if r.monetary > 100000 or r.frequency >= 5
                  else ("Regular" if r.monetary > 20000 or r.frequency >= 2 else "New"), axis=1)
    return rfm

def moving_average_forecast(monthly, periods=3):
    values = monthly["revenue"].tolist()
    months = monthly["month"].tolist()
    forecasts = []
    for i in range(periods):
        avg = sum(values[-3:]) / 3
        last = months[-1]
        y, m = int(last[:4]), int(last[5:])
        m += 1
        if m > 12: m, y = 1, y + 1
        next_month = f"{y}-{m:02d}"
        forecasts.append({"month": next_month, "revenue": round(avg, 2), "type": "Moving Avg"})
        values.append(avg)
        months.append(next_month)
    return pd.DataFrame(forecasts)

def linear_regression_forecast(monthly, periods=3):
    import numpy as np
    x = list(range(len(monthly)))
    y = monthly["revenue"].tolist()
    slope, intercept = np.polyfit(x, y, 1)
    months = monthly["month"].tolist()
    forecasts = []
    for i in range(1, periods + 1):
        predicted = intercept + slope * (len(x) + i - 1)
        last = months[-1]
        yr, mo = int(last[:4]), int(last[5:])
        mo += i
        while mo > 12: mo -= 12; yr += 1
        forecasts.append({"month": f"{yr}-{mo:02d}", "revenue": round(predicted, 2), "type": "Linear Reg"})
    return pd.DataFrame(forecasts)

# ── Charts ───────────────────────────────────────────────────────────────────

def fmt_inr(x, _):
    return f"₹{x/1000:.0f}K"

def chart_monthly_trend(monthly, ma_fc, lr_fc):
    fig, ax = plt.subplots(figsize=(10, 5))
    ax.plot(monthly["month"], monthly["revenue"], marker="o", label="Actual", linewidth=2, color="#2196F3")
    ax.plot(ma_fc["month"], ma_fc["revenue"], marker="s", linestyle="--", label="Moving Avg Forecast", color="#FF9800")
    ax.plot(lr_fc["month"], lr_fc["revenue"], marker="^", linestyle="--", label="Linear Reg Forecast", color="#4CAF50")
    ax.set_title("Monthly Sales Trend & Forecast", fontsize=14, fontweight="bold")
    ax.set_xlabel("Month"); ax.set_ylabel("Revenue (Rs)")
    ax.yaxis.set_major_formatter(mticker.FuncFormatter(fmt_inr))
    ax.legend(); ax.grid(axis="y", alpha=0.3)
    plt.xticks(rotation=45, ha="right"); plt.tight_layout()
    path = os.path.join(CHARTS_DIR, "monthly_trend.png")
    plt.savefig(path, dpi=120); plt.close()
    print(f"  Chart saved: {path}")

def chart_category(cat):
    fig, ax = plt.subplots(figsize=(6, 5))
    bars = ax.bar(cat["category"], cat["revenue"], color=["#2196F3","#FF9800","#4CAF50"])
    ax.set_title("Category-wise Revenue", fontsize=13, fontweight="bold")
    ax.set_ylabel("Revenue (Rs)")
    ax.yaxis.set_major_formatter(mticker.FuncFormatter(fmt_inr))
    for bar in bars:
        ax.text(bar.get_x() + bar.get_width()/2, bar.get_height() + 1000,
                f"₹{bar.get_height()/1000:.0f}K", ha="center", fontsize=9)
    plt.tight_layout()
    path = os.path.join(CHARTS_DIR, "category_sales.png")
    plt.savefig(path, dpi=120); plt.close()
    print(f"  Chart saved: {path}")

def chart_region(region):
    colors = ["#E91E63","#9C27B0","#00BCD4","#FF5722"]
    fig, ax = plt.subplots(figsize=(6, 5))
    wedges, texts, autotexts = ax.pie(
        region["revenue"], labels=region["region"], autopct="%1.1f%%",
        colors=colors, startangle=140)
    ax.set_title("Region-wise Sales Distribution", fontsize=13, fontweight="bold")
    plt.tight_layout()
    path = os.path.join(CHARTS_DIR, "region_sales.png")
    plt.savefig(path, dpi=120); plt.close()
    print(f"  Chart saved: {path}")

def chart_top_products(tp):
    fig, ax = plt.subplots(figsize=(8, 5))
    ax.barh(tp["product_name"][::-1], tp["revenue"][::-1], color="#3F51B5")
    ax.set_title("Top 5 Products by Revenue", fontsize=13, fontweight="bold")
    ax.set_xlabel("Revenue (Rs)")
    ax.xaxis.set_major_formatter(mticker.FuncFormatter(fmt_inr))
    plt.tight_layout()
    path = os.path.join(CHARTS_DIR, "top_products.png")
    plt.savefig(path, dpi=120); plt.close()
    print(f"  Chart saved: {path}")

def chart_rfm_segments(rfm):
    seg_counts = rfm["segment"].value_counts()
    fig, ax = plt.subplots(figsize=(6, 5))
    ax.bar(seg_counts.index, seg_counts.values, color=["#4CAF50","#2196F3","#FF9800"])
    ax.set_title("Customer Segmentation (RFM)", fontsize=13, fontweight="bold")
    ax.set_ylabel("Number of Customers")
    for i, v in enumerate(seg_counts.values):
        ax.text(i, v + 0.1, str(v), ha="center", fontweight="bold")
    plt.tight_layout()
    path = os.path.join(CHARTS_DIR, "rfm_segments.png")
    plt.savefig(path, dpi=120); plt.close()
    print(f"  Chart saved: {path}")

# ── CSV Report ───────────────────────────────────────────────────────────────

def export_csv_report(monthly, cat, region, tp, rfm, ma_fc, lr_fc):
    path = os.path.join(REPORT_DIR, "analytics_report.csv")
    with open(path, "w") as f:
        f.write("=== MONTHLY SALES ===\n")
        monthly.to_csv(f, index=False)
        f.write("\n=== CATEGORY SALES ===\n")
        cat.to_csv(f, index=False)
        f.write("\n=== REGION SALES ===\n")
        region.to_csv(f, index=False)
        f.write("\n=== TOP 5 PRODUCTS ===\n")
        tp.to_csv(f, index=False)
        f.write("\n=== RFM CUSTOMER SEGMENTS ===\n")
        rfm[["customer_id","name","region","recency","frequency","monetary","segment"]].to_csv(f, index=False)
        f.write("\n=== MOVING AVERAGE FORECAST ===\n")
        ma_fc.to_csv(f, index=False)
        f.write("\n=== LINEAR REGRESSION FORECAST ===\n")
        lr_fc.to_csv(f, index=False)
    print(f"  CSV report saved: {path}")

# ── Console Summary ──────────────────────────────────────────────────────────

def print_summary(sales, customers, monthly, cat, region, tp, rfm, ma_fc, lr_fc):
    sep = "=" * 60
    print(f"\n{sep}")
    print(f"{'PYTHON ANALYTICS REPORT':^60}")
    print(f"{'Intelligent Sales Forecasting System':^60}")
    print(sep)
    print(f"\n  Total Sales Records : {len(sales)}")
    print(f"  Total Revenue       : Rs. {sales['amount'].sum():,.2f}")
    print(f"  Total Customers     : {len(customers)}")
    print(f"  Avg Order Value     : Rs. {sales['amount'].mean():,.2f}")

    print(f"\n{'-'*60}")
    print(f"  MONTHLY SALES TREND")
    print(f"{'-'*60}")
    for _, row in monthly.iterrows():
        print(f"  {row['month']:<12} Rs. {row['revenue']:>12,.2f}")

    print(f"\n{'-'*60}")
    print(f"  MOVING AVERAGE FORECAST (Next 3 Months)")
    print(f"{'-'*60}")
    for _, row in ma_fc.iterrows():
        print(f"  {row['month']:<12} Rs. {row['revenue']:>12,.2f}")

    print(f"\n{'-'*60}")
    print(f"  LINEAR REGRESSION FORECAST (Next 3 Months)")
    print(f"{'-'*60}")
    for _, row in lr_fc.iterrows():
        print(f"  {row['month']:<12} Rs. {row['revenue']:>12,.2f}")

    print(f"\n{'-'*60}")
    print(f"  CATEGORY-WISE SALES")
    print(f"{'-'*60}")
    for _, row in cat.iterrows():
        print(f"  {row['category']:<15} Rs. {row['revenue']:>12,.2f}")

    print(f"\n{'-'*60}")
    print(f"  REGION-WISE SALES")
    print(f"{'-'*60}")
    for _, row in region.iterrows():
        print(f"  {row['region']:<10} Rs. {row['revenue']:>12,.2f}")

    print(f"\n{'-'*60}")
    print(f"  TOP 5 PRODUCTS")
    print(f"{'-'*60}")
    for _, row in tp.iterrows():
        print(f"  {row['product_name']:<22} Rs. {row['revenue']:>12,.2f}")

    print(f"\n{'-'*60}")
    print(f"  RFM CUSTOMER SEGMENTS")
    print(f"{'-'*60}")
    print(f"  {'Name':<20} {'Segment':<10} {'Revenue':>12}  {'Freq':>5}  {'Recency':>7}")
    print(f"  {'-'*58}")
    for _, row in rfm.sort_values("monetary", ascending=False).iterrows():
        print(f"  {row['name']:<20} {row['segment']:<10} Rs.{row['monetary']:>9,.0f}  {row['frequency']:>5}  {row['recency']:>5}d")
    print()

# ── Main ─────────────────────────────────────────────────────────────────────

def main():
    ensure_dirs()
    conn = connect()

    sales, customers, products = load_data(conn)
    conn.close()

    monthly = monthly_trend(sales)
    cat     = category_breakdown(sales)
    region  = region_breakdown(sales)
    tp      = top_products(sales)
    rfm     = rfm_segments(sales, customers)
    ma_fc   = moving_average_forecast(monthly)
    lr_fc   = linear_regression_forecast(monthly)

    print_summary(sales, customers, monthly, cat, region, tp, rfm, ma_fc, lr_fc)

    print(f"\n  Generating charts...")
    chart_monthly_trend(monthly, ma_fc, lr_fc)
    chart_category(cat)
    chart_region(region)
    chart_top_products(tp)
    chart_rfm_segments(rfm)

    export_csv_report(monthly, cat, region, tp, rfm, ma_fc, lr_fc)
    print(f"\n  Done. All outputs saved to '{REPORT_DIR}/' folder.\n")

if __name__ == "__main__":
    main()

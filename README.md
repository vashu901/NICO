# Intelligent Sales Forecasting & Customer Analytics System
**Course:** CSIT751 - Core Java | **Faculty:** Ajay Rastogi
**Team:** Vashu Satya Prakash & Sarim Raza

## Quick Start

```bash
chmod +x run.sh
./run.sh
```

Or manually:
```bash
mkdir -p out
javac -d out src/com/salesforecast/model/*.java src/com/salesforecast/util/*.java src/com/salesforecast/service/*.java src/com/salesforecast/ui/*.java
java -cp out com.salesforecast.ui.MainMenu
```

## Features
- Sales Management (record, view, filter by region/category)
- Sales Forecasting (Moving Average + Linear Regression)
- Customer Analytics (RFM Segmentation, CLV, Churn Detection)
- Reports (Sales Summary, Forecast, Customer Analytics)
- Product Inventory

## Project Report
See `docs/PROJECT_REPORT.md` for full documentation.

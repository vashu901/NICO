# 📊 NICO — Intelligent Sales Forecasting & Customer Analytics System

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=java)
![SQLite](https://img.shields.io/badge/SQLite-3.36-blue?style=flat-square&logo=sqlite)
![Python](https://img.shields.io/badge/Python-3.13-yellow?style=flat-square&logo=python)
![JFreeChart](https://img.shields.io/badge/JFreeChart-1.5.4-green?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-purple?style=flat-square)

> **Course:** CSIT751 - Core Java &nbsp;|&nbsp; **Faculty:** Ajay Rastogi  
> **Team:** Vashu Satya Prakash (A010202626056 · AIIT MCA 2026–2028) & Sarim Raza

---

## ✨ Features

| Module | Description |
|--------|-------------|
| 🔐 **Login** | Multi-user authentication with roles (Admin, Manager, Analyst, Viewer) |
| 🏠 **Dashboard** | Live KPI cards + 3 embedded JFreeChart charts |
| 🧾 **Sales** | Full CRUD — record, search, filter by region/category |
| 📈 **Forecast** | Moving Average + Linear Regression with trend visualization |
| 👥 **Customers** | RFM Segmentation, CLV calculation, Churn Risk detection |
| 📦 **Products** | Inventory with stock level indicators |
| 📋 **Reports** | Formatted reports with export to `.txt` |
| 🐍 **Python Analytics** | pandas + matplotlib charts + CSV export from SQLite |

---

## 🚀 Quick Start

### Prerequisites
- JDK 17 or higher
- Python 3.x with `pandas` and `matplotlib`

### Run the App
```bash
git clone https://github.com/vashu901/NICO.git
cd NICO
chmod +x run.sh
./run.sh
```

### Login Credentials
| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | Admin |
| vashu | vashu123 | Manager |
| sarim | sarim123 | Analyst |
| demo | demo | Viewer |

---

## 🗂️ Project Structure

```
NICO/
├── src/com/salesforecast/
│   ├── model/          → Customer, Sale, Product, ForecastResult
│   ├── service/        → SalesService, ForecastService, CustomerAnalyticsService, ReportService
│   ├── util/           → DatabaseManager (JDBC), DataStore
│   └── ui/             → LoginFrame, MainFrame, DashboardPanel, SalesPanel,
│                          ForecastPanel, CustomerPanel, ProductPanel, ReportsPanel
├── sql/
│   └── schema.sql      → SQLite schema with tables, indexes & views
├── python/
│   └── analytics.py    → pandas + matplotlib analytics on salesforecast.db
├── lib/
│   ├── sqlite-jdbc.jar → SQLite JDBC driver
│   └── jfreechart.jar  → Chart library
├── docs/
│   └── PROJECT_REPORT.md
└── run.sh              → One-click build & run
```

---

## 🛠️ Tech Stack

- **JDK 21** — Swing GUI, JDBC, Java Collections & Streams
- **SQLite** — Persistent storage via `sqlite-jdbc-3.36`
- **JFreeChart 1.5.4** — Embedded line, bar & pie charts
- **Python 3** — `pandas`, `matplotlib`, `sqlite3` for analytics & chart export

---

## 📐 Architecture

```
┌─────────────┐     ┌──────────────────┐     ┌─────────────┐
│  Swing GUI  │────▶│  Service Layer   │────▶│   SQLite DB │
│  (ui/)      │     │  (service/)      │     │  (.db file) │
└─────────────┘     └──────────────────┘     └─────────────┘
                            │
                    ┌───────▼────────┐
                    │ Python Script  │
                    │ (analytics.py) │
                    └────────────────┘
```

---

## 👨‍💻 Team

| Name | Roll No | Program |
|------|---------|---------|
| **Vashu Satya Prakash** | A010202626056 | AIIT MCA 2026–2028 |
| **Sarim Raza** | — | AIIT MCA 2026–2028 |

---

## 📄 License

MIT License — free to use for educational purposes.

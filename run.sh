#!/bin/bash
echo "============================================================"
echo "  Intelligent Sales Forecasting & Customer Analytics System"
echo "  CSIT751 - Core Java | Ajay Rastogi"
echo "  Vashu Satya Prakash & Sarim Raza"
echo "============================================================"

mkdir -p out reports

CP="lib/sqlite-jdbc.jar:lib/jfreechart.jar"

echo ""
echo "  [1/2] Compiling Java sources (JDK 21)..."
javac -cp "$CP" -d out \
  src/com/salesforecast/model/Customer.java \
  src/com/salesforecast/model/Sale.java \
  src/com/salesforecast/model/Product.java \
  src/com/salesforecast/model/ForecastResult.java \
  src/com/salesforecast/util/DatabaseManager.java \
  src/com/salesforecast/util/DataStore.java \
  src/com/salesforecast/service/SalesService.java \
  src/com/salesforecast/service/ForecastService.java \
  src/com/salesforecast/service/CustomerAnalyticsService.java \
  src/com/salesforecast/service/ReportService.java \
  src/com/salesforecast/ui/AppTheme.java \
  src/com/salesforecast/ui/LoginFrame.java \
  src/com/salesforecast/ui/DashboardPanel.java \
  src/com/salesforecast/ui/SalesPanel.java \
  src/com/salesforecast/ui/ForecastPanel.java \
  src/com/salesforecast/ui/CustomerPanel.java \
  src/com/salesforecast/ui/ProductPanel.java \
  src/com/salesforecast/ui/ReportsPanel.java \
  src/com/salesforecast/ui/MainFrame.java \
  src/com/salesforecast/ui/MainMenu.java

if [ $? -ne 0 ]; then
  echo "  [ERROR] Compilation failed."
  exit 1
fi
echo "  Compilation successful."

echo ""
echo "  [2/2] Launching GUI application..."
java -cp "out:$CP" com.salesforecast.ui.MainMenu

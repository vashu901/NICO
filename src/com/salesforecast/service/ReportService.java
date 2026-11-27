package com.salesforecast.service;

import com.salesforecast.model.Customer;
import com.salesforecast.model.ForecastResult;
import com.salesforecast.model.Sale;
import com.salesforecast.util.DataStore;

import java.util.List;
import java.util.Map;

public class ReportService {

    private ForecastService forecastService = new ForecastService();
    private CustomerAnalyticsService analyticsService = new CustomerAnalyticsService();

    public String generateSalesSummaryReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(line('=', 60)).append("\n");
        sb.append(center("SALES SUMMARY REPORT", 60)).append("\n");
        sb.append(line('=', 60)).append("\n\n");

        double total = DataStore.getSales().stream().mapToDouble(Sale::getAmount).sum();
        sb.append(String.format("  Total Sales Records : %d%n", DataStore.getSales().size()));
        sb.append(String.format("  Total Revenue       : Rs. %.2f%n", total));
        sb.append(String.format("  Total Customers     : %d%n", DataStore.getCustomers().size()));
        sb.append(String.format("  Avg Order Value     : Rs. %.2f%n", analyticsService.getAverageOrderValue()));

        sb.append("\n").append(line('-', 60)).append("\n");
        sb.append(center("MONTHLY SALES TREND", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        forecastService.getMonthlySales().forEach((k, v) ->
                sb.append(String.format("  %-12s : Rs. %10.2f  %s%n", k, v, bar(v, total))));

        sb.append("\n").append(line('-', 60)).append("\n");
        sb.append(center("CATEGORY-WISE SALES", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        forecastService.getCategorySales().forEach((k, v) ->
                sb.append(String.format("  %-15s : Rs. %10.2f%n", k, v)));

        sb.append("\n").append(line('-', 60)).append("\n");
        sb.append(center("REGION-WISE SALES", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        forecastService.getRegionSales().forEach((k, v) ->
                sb.append(String.format("  %-10s : Rs. %10.2f%n", k, v)));

        sb.append("\n").append(line('-', 60)).append("\n");
        sb.append(center("TOP 5 PRODUCTS", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        forecastService.getTopProducts(5).forEach((k, v) ->
                sb.append(String.format("  %-20s : Rs. %10.2f%n", k, v)));

        return sb.toString();
    }

    public String generateForecastReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(line('=', 60)).append("\n");
        sb.append(center("SALES FORECAST REPORT", 60)).append("\n");
        sb.append(line('=', 60)).append("\n\n");

        sb.append(center("Moving Average Forecast (Next 3 Months)", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        sb.append(String.format("  %-12s %-12s %-12s %-8s%n", "Period", "Predicted", "Range", "Trend"));
        sb.append(line('-', 60)).append("\n");
        for (ForecastResult r : forecastService.movingAverageForecast(3)) {
            sb.append(String.format("  %-12s Rs.%-9.0f (%.0f-%.0f) %-8s%n",
                    r.getPeriod(), r.getPredictedSales(), r.getLowerBound(), r.getUpperBound(), r.getTrend()));
        }

        sb.append("\n").append(center("Linear Regression Forecast (Next 3 Months)", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        sb.append(String.format("  %-12s %-12s %-12s %-8s%n", "Period", "Predicted", "Range", "Trend"));
        sb.append(line('-', 60)).append("\n");
        for (ForecastResult r : forecastService.linearRegressionForecast(3)) {
            sb.append(String.format("  %-12s Rs.%-9.0f (%.0f-%.0f) %-8s%n",
                    r.getPeriod(), r.getPredictedSales(), r.getLowerBound(), r.getUpperBound(), r.getTrend()));
        }
        return sb.toString();
    }

    public String generateCustomerReport() {
        analyticsService.updateCustomerSegments();
        StringBuilder sb = new StringBuilder();
        sb.append(line('=', 60)).append("\n");
        sb.append(center("CUSTOMER ANALYTICS REPORT", 60)).append("\n");
        sb.append(line('=', 60)).append("\n\n");

        sb.append(center("CUSTOMER SEGMENTATION (RFM)", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        analyticsService.getSegmentDistribution().forEach((k, v) ->
                sb.append(String.format("  %-12s : %d customers%n", k, v)));

        sb.append("\n").append(center("TOP 5 CUSTOMERS BY REVENUE", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        sb.append(String.format("  %-20s %-10s %-12s %-8s%n", "Name", "Segment", "Revenue", "CLV"));
        sb.append(line('-', 60)).append("\n");
        for (Customer c : analyticsService.getTopCustomers(5)) {
            sb.append(String.format("  %-20s %-10s Rs.%-9.0f Rs.%.0f%n",
                    c.getName(), c.getSegment(), c.getTotalRevenue(),
                    analyticsService.calculateCLV(c)));
        }

        sb.append("\n").append(center("CUSTOMERS BY REGION", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        analyticsService.getCustomersByRegion().forEach((k, v) ->
                sb.append(String.format("  %-10s : %d customers%n", k, v)));

        sb.append("\n").append(center("CHURN RISK CUSTOMERS", 60)).append("\n");
        sb.append(line('-', 60)).append("\n");
        List<Customer> churn = analyticsService.getChurnRiskCustomers();
        if (churn.isEmpty()) sb.append("  No churn risk customers detected.\n");
        else churn.forEach(c -> sb.append(String.format("  %s (%s)%n", c.getName(), c.getRegion())));

        return sb.toString();
    }

    private String line(char ch, int len) {
        return String.valueOf(ch).repeat(len);
    }

    private String center(String text, int width) {
        int pad = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, pad)) + text;
    }

    private String bar(double value, double total) {
        int bars = (int) ((value / total) * 20);
        return "[" + "#".repeat(bars) + " ".repeat(20 - bars) + "]";
    }
}

package com.salesforecast.service;

import com.salesforecast.model.ForecastResult;
import com.salesforecast.model.Sale;
import com.salesforecast.util.DataStore;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

public class ForecastService {

    // Monthly sales aggregation
    public Map<String, Double> getMonthlySales() {
        Map<String, Double> monthly = new TreeMap<>();
        for (Sale s : DataStore.getSales()) {
            String key = s.getSaleDate().getYear() + "-" +
                    String.format("%02d", s.getSaleDate().getMonthValue());
            monthly.merge(key, s.getAmount(), Double::sum);
        }
        return monthly;
    }

    // Moving Average Forecast (3-period)
    public List<ForecastResult> movingAverageForecast(int periods) {
        List<Double> values = new ArrayList<>(getMonthlySales().values());
        List<String> keys = new ArrayList<>(getMonthlySales().keySet());
        List<ForecastResult> results = new ArrayList<>();

        if (values.size() < 3) return results;

        for (int i = 0; i < periods; i++) {
            int n = values.size();
            double avg = (values.get(n - 1) + values.get(n - 2) + values.get(n - 3)) / 3.0;
            double margin = avg * 0.10;
            String lastKey = keys.get(keys.size() - 1);
            String nextPeriod = getNextMonth(lastKey, i + 1);

            double prevAvg = i == 0 ? (values.get(n - 2) + values.get(n - 3) + values.get(n - 4 < 0 ? 0 : n - 4)) / 3.0 : results.get(i - 1).getPredictedSales();
            String trend = avg > prevAvg * 1.02 ? "UP" : avg < prevAvg * 0.98 ? "DOWN" : "STABLE";

            results.add(new ForecastResult(nextPeriod, avg, avg - margin, avg + margin, trend));
            values.add(avg);
            keys.add(nextPeriod);
        }
        return results;
    }

    // Linear Regression Forecast
    public List<ForecastResult> linearRegressionForecast(int periods) {
        List<Double> values = new ArrayList<>(getMonthlySales().values());
        List<String> keys = new ArrayList<>(getMonthlySales().keySet());
        int n = values.size();

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += values.get(i);
            sumXY += i * values.get(i);
            sumX2 += (double) i * i;
        }
        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double intercept = (sumY - slope * sumX) / n;

        List<ForecastResult> results = new ArrayList<>();
        for (int i = 1; i <= periods; i++) {
            double predicted = intercept + slope * (n + i - 1);
            double margin = Math.abs(predicted * 0.08);
            String period = getNextMonth(keys.get(keys.size() - 1), i);
            String trend = slope > 0 ? "UP" : slope < 0 ? "DOWN" : "STABLE";
            results.add(new ForecastResult(period, predicted, predicted - margin, predicted + margin, trend));
        }
        return results;
    }

    // Category-wise sales breakdown
    public Map<String, Double> getCategorySales() {
        return DataStore.getSales().stream()
                .collect(Collectors.groupingBy(Sale::getCategory, Collectors.summingDouble(Sale::getAmount)));
    }

    // Region-wise sales breakdown
    public Map<String, Double> getRegionSales() {
        return DataStore.getSales().stream()
                .collect(Collectors.groupingBy(Sale::getRegion, Collectors.summingDouble(Sale::getAmount)));
    }

    // Top selling products
    public Map<String, Double> getTopProducts(int limit) {
        return DataStore.getSales().stream()
                .collect(Collectors.groupingBy(Sale::getProductName, Collectors.summingDouble(Sale::getAmount)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }

    private String getNextMonth(String yearMonth, int offset) {
        String[] parts = yearMonth.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        month += offset;
        while (month > 12) { month -= 12; year++; }
        return year + "-" + String.format("%02d", month);
    }
}

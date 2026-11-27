package com.salesforecast.model;

public class ForecastResult {
    private String period;
    private double predictedSales;
    private double lowerBound;
    private double upperBound;
    private String trend; // UP, DOWN, STABLE

    public ForecastResult(String period, double predictedSales, double lowerBound, double upperBound, String trend) {
        this.period = period;
        this.predictedSales = predictedSales;
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.trend = trend;
    }

    public String getPeriod() { return period; }
    public double getPredictedSales() { return predictedSales; }
    public double getLowerBound() { return lowerBound; }
    public double getUpperBound() { return upperBound; }
    public String getTrend() { return trend; }

    @Override
    public String toString() {
        return String.format("Forecast[Period=%s, Predicted=%.2f, Range=(%.2f - %.2f), Trend=%s]",
                period, predictedSales, lowerBound, upperBound, trend);
    }
}

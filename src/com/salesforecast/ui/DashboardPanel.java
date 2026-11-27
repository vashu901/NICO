package com.salesforecast.ui;

import com.salesforecast.service.CustomerAnalyticsService;
import com.salesforecast.service.ForecastService;
import com.salesforecast.service.SalesService;
import com.salesforecast.util.DataStore;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private final SalesService salesService = new SalesService();
    private final ForecastService forecastService = new ForecastService();
    private final CustomerAnalyticsService analyticsService = new CustomerAnalyticsService();

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        // Header
        JLabel header = new JLabel("Dashboard Overview");
        header.setFont(AppTheme.FONT_TITLE);
        header.setForeground(AppTheme.TEXT_PRIMARY);
        header.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(AppTheme.BG_DARK);
        center.add(buildKpiRow(), BorderLayout.NORTH);
        center.add(buildChartsRow(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel buildKpiRow() {
        double totalRevenue = salesService.getTotalRevenue();
        int totalSales = DataStore.getSales().size();
        int totalCustomers = DataStore.getCustomers().size();
        double avgOrder = totalSales > 0 ? totalRevenue / totalSales : 0;
        analyticsService.updateCustomerSegments();
        long premium = DataStore.getCustomers().stream().filter(c -> "Premium".equals(c.getSegment())).count();
        long churn = analyticsService.getChurnRiskCustomers().size();

        JPanel row = new JPanel(new GridLayout(1, 5, 12, 0));
        row.setBackground(AppTheme.BG_DARK);

        row.add(kpiCard("💰 Total Revenue",  "Rs. " + fmt(totalRevenue), AppTheme.SUCCESS));
        row.add(kpiCard("🧾 Total Sales",    String.valueOf(totalSales),  AppTheme.ACCENT));
        row.add(kpiCard("👥 Customers",      String.valueOf(totalCustomers), AppTheme.CHART_ORANGE));
        row.add(kpiCard("⭐ Premium",        String.valueOf(premium),     AppTheme.WARNING));
        row.add(kpiCard("⚠ Churn Risk",     String.valueOf(churn),       AppTheme.DANGER));
        return row;
    }

    private JPanel kpiCard(String title, String value, Color color) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(AppTheme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, color),
                new EmptyBorder(14, 16, 14, 16)));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AppTheme.FONT_SMALL);
        titleLbl.setForeground(AppTheme.TEXT_MUTED);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLbl.setForeground(color);
        valueLbl.setAlignmentX(LEFT_ALIGNMENT);

        p.add(titleLbl);
        p.add(Box.createVerticalStrut(6));
        p.add(valueLbl);
        return p;
    }

    private JPanel buildChartsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setBackground(AppTheme.BG_DARK);
        row.add(buildMonthlyChart());
        row.add(buildCategoryChart());
        row.add(buildRegionChart());
        return row;
    }

    private JPanel buildMonthlyChart() {
        Map<String, Double> monthly = forecastService.getMonthlySales();
        XYSeries series = new XYSeries("Revenue");
        int i = 0;
        for (double v : monthly.values()) series.add(i++, v);

        XYSeriesCollection dataset = new XYSeriesCollection(series);
        JFreeChart chart = ChartFactory.createXYLineChart(
                "Monthly Revenue Trend", "Month", "Revenue (Rs)", dataset,
                PlotOrientation.VERTICAL, false, true, false);

        styleChart(chart);
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(AppTheme.BG_CARD);
        plot.setDomainGridlinePaint(AppTheme.BORDER_COLOR);
        plot.setRangeGridlinePaint(AppTheme.BORDER_COLOR);

        XYLineAndShapeRenderer r = new XYLineAndShapeRenderer(true, true);
        r.setSeriesPaint(0, AppTheme.CHART_BLUE);
        r.setSeriesStroke(0, new BasicStroke(2.5f));
        r.setSeriesShapesVisible(0, true);
        plot.setRenderer(r);

        List<String> keys = new java.util.ArrayList<>(monthly.keySet());
        plot.getDomainAxis().setTickLabelFont(AppTheme.FONT_SMALL);
        plot.getDomainAxis().setLabelFont(AppTheme.FONT_SMALL);
        plot.getDomainAxis().setTickLabelPaint(AppTheme.TEXT_MUTED);
        plot.getRangeAxis().setTickLabelFont(AppTheme.FONT_SMALL);
        plot.getRangeAxis().setTickLabelPaint(AppTheme.TEXT_MUTED);

        return wrapChart(chart, "Monthly Sales Trend");
    }

    private JPanel buildCategoryChart() {
        Map<String, Double> catSales = forecastService.getCategorySales();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        catSales.forEach((k, v) -> dataset.addValue(v, "Revenue", k));

        JFreeChart chart = ChartFactory.createBarChart(
                "", "Category", "Revenue", dataset,
                PlotOrientation.VERTICAL, false, true, false);

        styleChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(AppTheme.BG_CARD);
        plot.setRangeGridlinePaint(AppTheme.BORDER_COLOR);

        BarRenderer br = (BarRenderer) plot.getRenderer();
        br.setSeriesPaint(0, AppTheme.CHART_GREEN);
        br.setDrawBarOutline(false);
        br.setShadowVisible(false);
        br.setMaximumBarWidth(0.35);

        plot.getDomainAxis().setTickLabelFont(AppTheme.FONT_SMALL);
        plot.getDomainAxis().setTickLabelPaint(AppTheme.TEXT_MUTED);
        plot.getRangeAxis().setTickLabelFont(AppTheme.FONT_SMALL);
        plot.getRangeAxis().setTickLabelPaint(AppTheme.TEXT_MUTED);

        return wrapChart(chart, "Sales by Category");
    }

    private JPanel buildRegionChart() {
        Map<String, Double> regionSales = forecastService.getRegionSales();
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        regionSales.forEach(dataset::setValue);

        JFreeChart chart = ChartFactory.createPieChart("", dataset, true, true, false);
        styleChart(chart);

        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setBackgroundPaint(AppTheme.BG_CARD);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        Color[] colors = {AppTheme.CHART_BLUE, AppTheme.CHART_GREEN, AppTheme.CHART_ORANGE, AppTheme.CHART_PINK};
        int ci = 0;
        for (String key : regionSales.keySet()) plot.setSectionPaint(key, colors[ci++ % colors.length]);
        plot.setLabelFont(AppTheme.FONT_SMALL);
        plot.setLabelBackgroundPaint(AppTheme.BG_CARD);
        plot.setLabelOutlinePaint(AppTheme.BORDER_COLOR);
        plot.setLabelShadowPaint(null);
        plot.setLabelPaint(AppTheme.TEXT_PRIMARY);

        chart.getLegend().setBackgroundPaint(AppTheme.BG_CARD);
        chart.getLegend().setItemFont(AppTheme.FONT_SMALL);
        chart.getLegend().setItemPaint(AppTheme.TEXT_PRIMARY);

        return wrapChart(chart, "Sales by Region");
    }

    private JPanel wrapChart(JFreeChart chart, String title) {
        JPanel card = AppTheme.card(title);
        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(AppTheme.BG_CARD);
        cp.setPreferredSize(new Dimension(300, 220));
        card.add(cp, BorderLayout.CENTER);
        return card;
    }

    private void styleChart(JFreeChart chart) {
        chart.setBackgroundPaint(AppTheme.BG_CARD);
        chart.getTitle().setFont(AppTheme.FONT_SMALL);
        chart.getTitle().setPaint(AppTheme.TEXT_MUTED);
    }

    private String fmt(double v) {
        return NumberFormat.getNumberInstance(Locale.US).format((long) v);
    }
}

package com.salesforecast.ui;

import com.salesforecast.model.ForecastResult;
import com.salesforecast.service.ForecastService;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ForecastPanel extends JPanel {

    private final ForecastService forecastService = new ForecastService();

    public ForecastPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppTheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("Sales Forecasting");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, buildChartPanel(), buildTablesPanel());
        split.setDividerLocation(320);
        split.setBackground(AppTheme.BG_DARK);
        split.setBorder(null);
        split.setDividerSize(6);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildChartPanel() {
        Map<String, Double> monthly = forecastService.getMonthlySales();
        List<ForecastResult> maFc = forecastService.movingAverageForecast(3);
        List<ForecastResult> lrFc = forecastService.linearRegressionForecast(3);

        List<String> allKeys = new ArrayList<>(monthly.keySet());
        maFc.forEach(r -> allKeys.add(r.getPeriod()));

        XYSeries actual = new XYSeries("Actual");
        XYSeries ma     = new XYSeries("Moving Avg Forecast");
        XYSeries lr     = new XYSeries("Linear Reg Forecast");

        int i = 0;
        for (double v : monthly.values()) { actual.add(i, v); i++; }

        int base = monthly.size() - 1;
        for (int j = 0; j < maFc.size(); j++) ma.add(base + j + 1, maFc.get(j).getPredictedSales());
        for (int j = 0; j < lrFc.size(); j++) lr.add(base + j + 1, lrFc.get(j).getPredictedSales());

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(actual);
        dataset.addSeries(ma);
        dataset.addSeries(lr);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Sales Trend & Forecast", "Period", "Revenue (Rs)",
                dataset, PlotOrientation.VERTICAL, true, true, false);

        chart.setBackgroundPaint(AppTheme.BG_CARD);
        chart.getLegend().setBackgroundPaint(AppTheme.BG_CARD);
        chart.getLegend().setItemPaint(AppTheme.TEXT_PRIMARY);
        chart.getLegend().setItemFont(AppTheme.FONT_SMALL);

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(AppTheme.BG_CARD);
        plot.setDomainGridlinePaint(AppTheme.BORDER_COLOR);
        plot.setRangeGridlinePaint(AppTheme.BORDER_COLOR);
        plot.getDomainAxis().setTickLabelPaint(AppTheme.TEXT_MUTED);
        plot.getDomainAxis().setTickLabelFont(AppTheme.FONT_SMALL);
        plot.getRangeAxis().setTickLabelPaint(AppTheme.TEXT_MUTED);
        plot.getRangeAxis().setTickLabelFont(AppTheme.FONT_SMALL);

        XYLineAndShapeRenderer r = new XYLineAndShapeRenderer();
        r.setSeriesPaint(0, AppTheme.CHART_BLUE);
        r.setSeriesStroke(0, new BasicStroke(2.5f));
        r.setSeriesShapesVisible(0, true);
        r.setSeriesPaint(1, AppTheme.CHART_ORANGE);
        r.setSeriesStroke(1, new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 4f}, 0f));
        r.setSeriesShapesVisible(1, true);
        r.setSeriesPaint(2, AppTheme.CHART_GREEN);
        r.setSeriesStroke(2, new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4f, 4f}, 0f));
        r.setSeriesShapesVisible(2, true);
        plot.setRenderer(r);

        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(AppTheme.BG_CARD);

        JPanel card = AppTheme.card("Forecast Chart");
        card.add(cp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTablesPanel() {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setBackground(AppTheme.BG_DARK);
        row.add(buildForecastTable("Moving Average Forecast", forecastService.movingAverageForecast(3)));
        row.add(buildForecastTable("Linear Regression Forecast", forecastService.linearRegressionForecast(3)));
        return row;
    }

    private JPanel buildForecastTable(String title, List<ForecastResult> results) {
        String[] cols = {"Period", "Predicted (Rs)", "Lower Bound", "Upper Bound", "Trend"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (ForecastResult r : results) {
            model.addRow(new Object[]{
                r.getPeriod(),
                String.format("%,.2f", r.getPredictedSales()),
                String.format("%,.2f", r.getLowerBound()),
                String.format("%,.2f", r.getUpperBound()),
                r.getTrend()
            });
        }
        JTable t = AppTheme.styledTable(model);
        // Color trend column
        t.getColumnModel().getColumn(4).setCellRenderer((tbl, value, sel, foc, row, col) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString(), SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setFont(AppTheme.FONT_BODY);
            String v = value == null ? "" : value.toString();
            lbl.setForeground("UP".equals(v) ? AppTheme.SUCCESS : "DOWN".equals(v) ? AppTheme.DANGER : AppTheme.WARNING);
            lbl.setBackground(sel ? AppTheme.ACCENT : AppTheme.BG_CARD);
            return lbl;
        });

        JPanel card = AppTheme.card(title);
        card.add(AppTheme.styledScroll(t), BorderLayout.CENTER);
        return card;
    }
}

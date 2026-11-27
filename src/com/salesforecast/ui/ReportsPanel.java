package com.salesforecast.ui;

import com.salesforecast.service.ReportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;

public class ReportsPanel extends JPanel {

    private final ReportService reportService = new ReportService();

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("Reports");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 4, 0));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(AppTheme.BG_DARK);
        tabs.setForeground(AppTheme.TEXT_PRIMARY);
        tabs.setFont(AppTheme.FONT_BODY);

        tabs.addTab("📊 Sales Summary",    buildReportTab(reportService.generateSalesSummaryReport(), "sales_summary"));
        tabs.addTab("📈 Forecast",         buildReportTab(reportService.generateForecastReport(),     "forecast"));
        tabs.addTab("👥 Customer Analytics", buildReportTab(reportService.generateCustomerReport(),   "customer_analytics"));

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildReportTab(String content, String filename) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(AppTheme.BG_DARK);
        p.setBorder(new EmptyBorder(12, 0, 0, 0));

        JTextArea area = new JTextArea(content);
        area.setFont(AppTheme.FONT_MONO);
        area.setBackground(AppTheme.BG_CARD);
        area.setForeground(AppTheme.TEXT_PRIMARY);
        area.setEditable(false);
        area.setBorder(new EmptyBorder(12, 14, 12, 14));
        area.setCaretColor(AppTheme.TEXT_PRIMARY);

        JScrollPane scroll = AppTheme.styledScroll(area);
        p.add(scroll, BorderLayout.CENTER);

        JButton exportBtn = AppTheme.primaryButton("⬇ Export as .txt");
        exportBtn.addActionListener(e -> {
            try (FileWriter fw = new FileWriter("reports/" + filename + ".txt")) {
                fw.write(content);
                JOptionPane.showMessageDialog(this, "Saved to reports/" + filename + ".txt", "Exported", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(AppTheme.BG_DARK);
        bottom.add(exportBtn);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }
}

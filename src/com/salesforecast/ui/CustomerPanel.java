package com.salesforecast.ui;

import com.salesforecast.model.Customer;
import com.salesforecast.service.CustomerAnalyticsService;
import com.salesforecast.service.SalesService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class CustomerPanel extends JPanel {

    private final SalesService salesService = new SalesService();
    private final CustomerAnalyticsService analyticsService = new CustomerAnalyticsService();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    public CustomerPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(AppTheme.BG_DARK);

        JLabel title = new JLabel("Customer Analytics");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setBackground(AppTheme.BG_DARK);

        searchField = AppTheme.styledField(18);
        JButton searchBtn  = AppTheme.primaryButton("🔍 Search");
        JButton addBtn     = AppTheme.successButton("＋ Add Customer");
        JButton rfmBtn     = AppTheme.primaryButton("⟳ Update RFM");
        JButton refreshBtn = AppTheme.primaryButton("↻ Refresh");

        searchBtn.addActionListener(e -> filterTable(searchField.getText()));
        addBtn.addActionListener(e -> showAddDialog());
        rfmBtn.addActionListener(e -> { analyticsService.updateCustomerSegments(); loadTable(); showToast("RFM segments updated!"); });
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadTable(); });

        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(addBtn);
        controls.add(rfmBtn);
        controls.add(refreshBtn);
        header.add(controls, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(AppTheme.BG_DARK);
        center.add(buildSegmentBar(), BorderLayout.NORTH);
        center.add(buildTable(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel buildSegmentBar() {
        analyticsService.updateCustomerSegments();
        Map<String, Long> dist = analyticsService.getSegmentDistribution();
        List<Customer> churn = analyticsService.getChurnRiskCustomers();

        JPanel row = new JPanel(new GridLayout(1, 4, 10, 0));
        row.setBackground(AppTheme.BG_DARK);

        long premium = dist.getOrDefault("Premium", 0L);
        long regular = dist.getOrDefault("Regular", 0L);
        long newCust = dist.getOrDefault("New", 0L);

        row.add(segCard("⭐ Premium", String.valueOf(premium), AppTheme.WARNING));
        row.add(segCard("✅ Regular", String.valueOf(regular), AppTheme.SUCCESS));
        row.add(segCard("🆕 New",     String.valueOf(newCust), AppTheme.ACCENT));
        row.add(segCard("⚠ Churn Risk", String.valueOf(churn.size()), AppTheme.DANGER));
        return row;
    }

    private JPanel segCard(String label, String value, Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppTheme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, color),
                new EmptyBorder(10, 14, 10, 14)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_SMALL);
        lbl.setForeground(AppTheme.TEXT_MUTED);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 22));
        val.setForeground(color);
        p.add(lbl, BorderLayout.NORTH);
        p.add(val, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildTable() {
        String[] cols = {"ID", "Name", "Email", "Phone", "Region", "Segment", "Revenue (Rs)", "CLV (Rs)", "Purchases"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = AppTheme.styledTable(tableModel);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);

        // Segment badge renderer
        table.getColumnModel().getColumn(5).setCellRenderer((tbl, value, sel, foc, row, col) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString(), SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String v = value == null ? "" : value.toString();
            Color bg = "Premium".equals(v) ? AppTheme.WARNING : "Regular".equals(v) ? AppTheme.SUCCESS : AppTheme.ACCENT;
            lbl.setBackground(sel ? AppTheme.ACCENT : bg);
            lbl.setForeground(Color.BLACK);
            lbl.setBorder(new EmptyBorder(2, 6, 2, 6));
            return lbl;
        });

        loadTable();

        JPanel card = AppTheme.card("Customer List");
        card.add(AppTheme.styledScroll(table), BorderLayout.CENTER);
        return card;
    }

    void loadTable() {
        tableModel.setRowCount(0);
        for (Customer c : salesService.getAllCustomers()) {
            double clv = analyticsService.calculateCLV(c);
            tableModel.addRow(new Object[]{
                c.getCustomerId(), c.getName(), c.getEmail(), c.getPhone(),
                c.getRegion(), c.getSegment(),
                String.format("%,.2f", c.getTotalRevenue()),
                String.format("%,.2f", clv),
                c.getPurchaseHistory().size()
            });
        }
    }

    private void filterTable(String query) {
        tableModel.setRowCount(0);
        String q = query.toLowerCase();
        for (Customer c : salesService.getAllCustomers()) {
            if (c.getName().toLowerCase().contains(q) ||
                c.getRegion().toLowerCase().contains(q) ||
                c.getSegment().toLowerCase().contains(q) ||
                c.getEmail().toLowerCase().contains(q)) {
                double clv = analyticsService.calculateCLV(c);
                tableModel.addRow(new Object[]{
                    c.getCustomerId(), c.getName(), c.getEmail(), c.getPhone(),
                    c.getRegion(), c.getSegment(),
                    String.format("%,.2f", c.getTotalRevenue()),
                    String.format("%,.2f", clv),
                    c.getPurchaseHistory().size()
                });
            }
        }
    }

    private void showAddDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Customer", true);
        dlg.setSize(400, 360);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppTheme.BG_CARD);
        p.setBorder(new EmptyBorder(24, 28, 24, 28));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(5, 0, 5, 0);
        gc.gridx = 0; gc.weightx = 1;

        JTextField nameField   = AppTheme.styledField(20);
        JTextField emailField  = AppTheme.styledField(20);
        JTextField phoneField  = AppTheme.styledField(20);
        JComboBox<String> regionBox = AppTheme.styledCombo("North", "South", "East", "West");

        String[] labels = {"Full Name", "Email Address", "Phone Number", "Region"};
        Component[] inputs = {nameField, emailField, phoneField, regionBox};

        for (int i = 0; i < labels.length; i++) {
            gc.gridy = i * 2;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(AppTheme.FONT_SMALL);
            lbl.setForeground(AppTheme.TEXT_MUTED);
            p.add(lbl, gc);
            gc.gridy = i * 2 + 1;
            p.add(inputs[i], gc);
        }

        JButton save = AppTheme.successButton("Add Customer");
        gc.gridy = labels.length * 2 + 1;
        gc.insets = new Insets(16, 0, 0, 0);
        p.add(save, gc);

        save.addActionListener(e -> {
            String name  = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String region = (String) regionBox.getSelectedItem();
            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Name and email are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            salesService.addCustomer(name, email, phone, region);
            loadTable();
            dlg.dispose();
            showToast("Customer added successfully!");
        });

        dlg.setContentPane(p);
        dlg.setVisible(true);
    }

    private void showToast(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}

package com.salesforecast.ui;

import com.salesforecast.model.Sale;
import com.salesforecast.service.SalesService;
import com.salesforecast.util.DataStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class SalesPanel extends JPanel {

    private final SalesService salesService = new SalesService();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    public SalesPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        // Header row
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(AppTheme.BG_DARK);

        JLabel title = new JLabel("Sales Management");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setBackground(AppTheme.BG_DARK);

        searchField = AppTheme.styledField(18);
        searchField.putClientProperty("JTextField.placeholderText", "Search product / region...");
        searchField.addActionListener(e -> filterTable(searchField.getText()));

        JButton searchBtn  = AppTheme.primaryButton("🔍 Search");
        JButton addBtn     = AppTheme.successButton("＋ New Sale");
        JButton refreshBtn = AppTheme.primaryButton("↻ Refresh");

        searchBtn.addActionListener(e -> filterTable(searchField.getText()));
        addBtn.addActionListener(e -> showAddDialog());
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadTable(); });

        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(addBtn);
        controls.add(refreshBtn);
        header.add(controls, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Stats bar
        add(buildStatsBar(), BorderLayout.CENTER);
    }

    private JPanel buildStatsBar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBackground(AppTheme.BG_DARK);

        // Quick stats
        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0));
        stats.setBackground(AppTheme.BG_DARK);

        double total = salesService.getTotalRevenue();
        int count = DataStore.getSales().size();
        double avg = count > 0 ? total / count : 0;

        stats.add(miniStat("Total Revenue", String.format("Rs. %,.0f", total), AppTheme.SUCCESS));
        stats.add(miniStat("Total Transactions", String.valueOf(count), AppTheme.ACCENT));
        stats.add(miniStat("Avg Order Value", String.format("Rs. %,.0f", avg), AppTheme.CHART_ORANGE));
        stats.add(miniStat("Products Sold", String.valueOf(DataStore.getSales().stream().mapToInt(Sale::getQuantity).sum()), AppTheme.WARNING));

        wrapper.add(stats, BorderLayout.NORTH);
        wrapper.add(buildTable(), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel miniStat(String label, String value, Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppTheme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, color),
                new EmptyBorder(8, 12, 8, 12)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_SMALL);
        lbl.setForeground(AppTheme.TEXT_MUTED);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 16));
        val.setForeground(color);
        p.add(lbl, BorderLayout.NORTH);
        p.add(val, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildTable() {
        String[] cols = {"ID", "Customer ID", "Product", "Category", "Amount (Rs)", "Qty", "Date", "Region"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = AppTheme.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);

        loadTable();

        JPanel card = AppTheme.card("All Sales Records");
        card.add(AppTheme.styledScroll(table), BorderLayout.CENTER);
        return card;
    }

    void loadTable() {
        tableModel.setRowCount(0);
        for (Sale s : salesService.getAllSales()) {
            tableModel.addRow(new Object[]{
                s.getSaleId(), s.getCustomerId(), s.getProductName(),
                s.getCategory(), String.format("%,.2f", s.getAmount()),
                s.getQuantity(), s.getSaleDate(), s.getRegion()
            });
        }
    }

    private void filterTable(String query) {
        tableModel.setRowCount(0);
        String q = query.toLowerCase();
        for (Sale s : salesService.getAllSales()) {
            if (s.getProductName().toLowerCase().contains(q) ||
                s.getRegion().toLowerCase().contains(q) ||
                s.getCategory().toLowerCase().contains(q)) {
                tableModel.addRow(new Object[]{
                    s.getSaleId(), s.getCustomerId(), s.getProductName(),
                    s.getCategory(), String.format("%,.2f", s.getAmount()),
                    s.getQuantity(), s.getSaleDate(), s.getRegion()
                });
            }
        }
    }

    private void showAddDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Record New Sale", true);
        dlg.setSize(420, 420);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppTheme.BG_CARD);
        p.setBorder(new EmptyBorder(24, 28, 24, 28));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(5, 0, 5, 0);
        gc.gridx = 0; gc.weightx = 1;

        JTextField custId   = AppTheme.styledField(20);
        JTextField product  = AppTheme.styledField(20);
        JComboBox<String> category = AppTheme.styledCombo("Electronics", "Furniture", "Stationery", "Clothing", "Food");
        JTextField amount   = AppTheme.styledField(20);
        JTextField qty      = AppTheme.styledField(20);
        JComboBox<String> region = AppTheme.styledCombo("North", "South", "East", "West");

        String[][] fields = {{"Customer ID", null}, {"Product Name", null}, {"Category", null},
                             {"Amount (Rs)", null}, {"Quantity", null}, {"Region", null}};
        Component[] inputs = {custId, product, category, amount, qty, region};

        for (int i = 0; i < fields.length; i++) {
            gc.gridy = i * 2;
            JLabel lbl = new JLabel(fields[i][0]);
            lbl.setFont(AppTheme.FONT_SMALL);
            lbl.setForeground(AppTheme.TEXT_MUTED);
            p.add(lbl, gc);
            gc.gridy = i * 2 + 1;
            p.add(inputs[i], gc);
        }

        JButton save = AppTheme.successButton("Save Sale");
        gc.gridy = fields.length * 2 + 1;
        gc.insets = new Insets(16, 0, 0, 0);
        p.add(save, gc);

        save.addActionListener(e -> {
            try {
                int cid = Integer.parseInt(custId.getText().trim());
                String prod = product.getText().trim();
                String cat  = (String) category.getSelectedItem();
                double amt  = Double.parseDouble(amount.getText().trim());
                int q       = Integer.parseInt(qty.getText().trim());
                String reg  = (String) region.getSelectedItem();
                if (prod.isEmpty()) throw new IllegalArgumentException("Product name required");
                salesService.recordSale(cid, prod, cat, amt, q, reg);
                loadTable();
                dlg.dispose();
                showToast("Sale recorded successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Please enter valid numeric values.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dlg.setContentPane(p);
        dlg.setVisible(true);
    }

    private void showToast(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}

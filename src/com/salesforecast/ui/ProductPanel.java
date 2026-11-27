package com.salesforecast.ui;

import com.salesforecast.model.Product;
import com.salesforecast.util.DataStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProductPanel extends JPanel {

    private DefaultTableModel tableModel;

    public ProductPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("Product Inventory");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));
        add(title, BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }

    private JPanel buildTable() {
        String[] cols = {"ID", "Product Name", "Category", "Price (Rs)", "Stock", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = AppTheme.styledTable(tableModel);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);

        // Stock status renderer
        table.getColumnModel().getColumn(5).setCellRenderer((tbl, value, sel, foc, row, col) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString(), SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String v = value == null ? "" : value.toString();
            Color bg = "HIGH".equals(v) ? AppTheme.SUCCESS : "MEDIUM".equals(v) ? AppTheme.WARNING : AppTheme.DANGER;
            lbl.setBackground(sel ? AppTheme.ACCENT : bg);
            lbl.setForeground(Color.BLACK);
            return lbl;
        });

        loadTable(table);

        JPanel card = AppTheme.card("All Products");
        card.add(AppTheme.styledScroll(table), BorderLayout.CENTER);
        return card;
    }

    private void loadTable(JTable table) {
        tableModel.setRowCount(0);
        for (Product p : DataStore.getProducts()) {
            String status = p.getStock() > 100 ? "HIGH" : p.getStock() > 30 ? "MEDIUM" : "LOW";
            tableModel.addRow(new Object[]{
                p.getProductId(), p.getName(), p.getCategory(),
                String.format("%,.2f", p.getPrice()), p.getStock(), status
            });
        }
    }
}

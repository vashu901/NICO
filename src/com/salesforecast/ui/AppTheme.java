package com.salesforecast.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AppTheme {
    // Palette
    public static final Color BG_DARK       = new Color(18, 18, 35);
    public static final Color BG_CARD       = new Color(28, 28, 50);
    public static final Color BG_SIDEBAR    = new Color(22, 22, 42);
    public static final Color ACCENT        = new Color(99, 102, 241);   // indigo
    public static final Color ACCENT_HOVER  = new Color(79,  82, 221);
    public static final Color SUCCESS       = new Color(34, 197, 94);
    public static final Color WARNING       = new Color(251, 191, 36);
    public static final Color DANGER        = new Color(239, 68, 68);
    public static final Color TEXT_PRIMARY  = new Color(241, 241, 255);
    public static final Color TEXT_MUTED    = new Color(148, 148, 180);
    public static final Color BORDER_COLOR  = new Color(45, 45, 75);
    public static final Color TABLE_ALT     = new Color(32, 32, 58);
    public static final Color CHART_BLUE    = new Color(99, 102, 241);
    public static final Color CHART_GREEN   = new Color(34, 197, 94);
    public static final Color CHART_ORANGE  = new Color(251, 146, 60);
    public static final Color CHART_PINK    = new Color(236, 72, 153);

    // Fonts
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.PLAIN, 12);

    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background",          BG_DARK);
        UIManager.put("OptionPane.background",     BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("TextField.background",      BG_CARD);
        UIManager.put("TextField.foreground",      TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", TEXT_PRIMARY);
        UIManager.put("TextField.border",          BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR), new EmptyBorder(4,8,4,8)));
        UIManager.put("ComboBox.background",       BG_CARD);
        UIManager.put("ComboBox.foreground",       TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ScrollBar.background",      BG_DARK);
        UIManager.put("ScrollBar.thumb",           BORDER_COLOR);
        UIManager.put("ScrollBar.track",           BG_DARK);
        UIManager.put("ScrollPane.background",     BG_DARK);
        UIManager.put("Table.background",          BG_CARD);
        UIManager.put("Table.foreground",          TEXT_PRIMARY);
        UIManager.put("Table.gridColor",           BORDER_COLOR);
        UIManager.put("Table.selectionBackground", ACCENT);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background",    BG_SIDEBAR);
        UIManager.put("TableHeader.foreground",    TEXT_PRIMARY);
        UIManager.put("Label.foreground",          TEXT_PRIMARY);
        UIManager.put("Button.background",         ACCENT);
        UIManager.put("Button.foreground",         Color.WHITE);
        UIManager.put("Button.focus",              new Color(0,0,0,0));
        UIManager.put("TabbedPane.background",     BG_DARK);
        UIManager.put("TabbedPane.foreground",     TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected",       BG_CARD);
        UIManager.put("TabbedPane.contentAreaColor", BG_DARK);
        UIManager.put("PasswordField.background",  BG_CARD);
        UIManager.put("PasswordField.foreground",  TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", TEXT_PRIMARY);
    }

    // Factory helpers
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(ACCENT_HOVER); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(ACCENT); }
        });
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(DANGER);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(DANGER.darker()); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(DANGER); }
        });
        return btn;
    }

    public static JButton successButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(SUCCESS);
        btn.setForeground(Color.BLACK);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(SUCCESS.darker()); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(SUCCESS); }
        });
        return btn;
    }

    public static JPanel card(String title) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(14, 16, 14, 16)));
        if (title != null && !title.isEmpty()) {
            JLabel lbl = new JLabel(title);
            lbl.setFont(FONT_HEADING);
            lbl.setForeground(TEXT_PRIMARY);
            lbl.setBorder(new EmptyBorder(0, 0, 8, 0));
            p.add(lbl, BorderLayout.NORTH);
        }
        return p;
    }

    public static JLabel kpiLabel(String value, Color color) {
        JLabel l = new JLabel(value, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 26));
        l.setForeground(color);
        return l;
    }

    public static JLabel subLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(FONT_SMALL);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    public static JTextField styledField(int cols) {
        JTextField f = new JTextField(cols);
        f.setBackground(BG_DARK);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(TEXT_PRIMARY);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    public static JComboBox<String> styledCombo(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_DARK);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_BODY);
        return cb;
    }

    public static JScrollPane styledScroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBackground(BG_DARK);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        return sp;
    }

    public static JTable styledTable(javax.swing.table.TableModel model) {
        JTable t = new JTable(model);
        t.setBackground(BG_CARD);
        t.setForeground(TEXT_PRIMARY);
        t.setFont(FONT_BODY);
        t.setRowHeight(30);
        t.setGridColor(BORDER_COLOR);
        t.setSelectionBackground(ACCENT);
        t.setSelectionForeground(Color.WHITE);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.getTableHeader().setBackground(BG_SIDEBAR);
        t.getTableHeader().setForeground(TEXT_PRIMARY);
        t.getTableHeader().setFont(FONT_HEADING);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,2,0,ACCENT));
        t.setAutoCreateRowSorter(true);
        return t;
    }
}

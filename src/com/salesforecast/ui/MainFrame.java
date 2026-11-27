package com.salesforecast.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {

    private final String username;
    private final String role;
    private JPanel contentArea;
    private JLabel statusLabel;
    private JLabel clockLabel;

    // Sidebar button references for active state
    private final JButton[] navButtons = new JButton[6];
    private int activeIndex = 0;

    public MainFrame(String username, String role) {
        this.username = username;
        this.role = role;
        setTitle("NICO — " + username);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        buildUI();
        startClock();
    }

    private void buildUI() {
        add(buildSidebar(), BorderLayout.WEST);
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(AppTheme.BG_DARK);
        add(contentArea, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
        showPanel(0); // Dashboard by default
    }

    // ── Sidebar ──────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppTheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AppTheme.BORDER_COLOR));

        // Logo area
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBackground(AppTheme.BG_SIDEBAR);
        logoPanel.setBorder(new EmptyBorder(22, 18, 18, 18));
        logoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel logo = new JLabel("📊 NICO");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logo.setForeground(AppTheme.TEXT_PRIMARY);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Sales Forecasting & Analytics");
        tagline.setFont(AppTheme.FONT_SMALL);
        tagline.setForeground(AppTheme.TEXT_MUTED);
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        logoPanel.add(logo);
        logoPanel.add(Box.createVerticalStrut(3));
        logoPanel.add(tagline);
        sidebar.add(logoPanel);

        // Divider
        sidebar.add(divider());

        // Nav items
        String[][] navItems = {
            {"🏠", "Dashboard"},
            {"🧾", "Sales"},
            {"📈", "Forecast"},
            {"👥", "Customers"},
            {"📦", "Products"},
            {"📋", "Reports"}
        };

        for (int i = 0; i < navItems.length; i++) {
            final int idx = i;
            JButton btn = navButton(navItems[i][0] + "  " + navItems[i][1]);
            navButtons[i] = btn;
            btn.addActionListener(e -> showPanel(idx));
            sidebar.add(btn);
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(divider());

        // User info at bottom
        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBackground(AppTheme.BG_SIDEBAR);
        userPanel.setBorder(new EmptyBorder(14, 18, 14, 18));
        userPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel userLbl = new JLabel("👤 " + username);
        userLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLbl.setForeground(AppTheme.TEXT_PRIMARY);
        userLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel roleLbl = new JLabel(role);
        roleLbl.setFont(AppTheme.FONT_SMALL);
        roleLbl.setForeground(AppTheme.ACCENT);
        roleLbl.setAlignmentX(LEFT_ALIGNMENT);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(AppTheme.FONT_SMALL);
        logoutBtn.setForeground(AppTheme.DANGER);
        logoutBtn.setBackground(AppTheme.BG_SIDEBAR);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        });

        userPanel.add(userLbl);
        userPanel.add(Box.createVerticalStrut(2));
        userPanel.add(roleLbl);
        userPanel.add(Box.createVerticalStrut(6));
        userPanel.add(logoutBtn);
        sidebar.add(userPanel);

        return sidebar;
    }

    private JButton navButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppTheme.FONT_BODY);
        btn.setForeground(AppTheme.TEXT_MUTED);
        btn.setBackground(AppTheme.BG_SIDEBAR);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn.getBackground() != AppTheme.ACCENT)
                    btn.setBackground(AppTheme.BG_DARK);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn.getBackground() != AppTheme.ACCENT)
                    btn.setBackground(AppTheme.BG_SIDEBAR);
            }
        });
        return btn;
    }

    private JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.BORDER_COLOR);
        sep.setBackground(AppTheme.BG_SIDEBAR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ── Status Bar ───────────────────────────────────────────────────────────

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(AppTheme.BG_SIDEBAR);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR),
                new EmptyBorder(4, 14, 4, 14)));
        bar.setPreferredSize(new Dimension(0, 28));

        statusLabel = new JLabel("● Connected to salesforecast.db  |  NICO  |  CSIT751 — Core Java");
        statusLabel.setFont(AppTheme.FONT_SMALL);
        statusLabel.setForeground(AppTheme.SUCCESS);

        clockLabel = new JLabel();
        clockLabel.setFont(AppTheme.FONT_SMALL);
        clockLabel.setForeground(AppTheme.TEXT_MUTED);

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(clockLabel, BorderLayout.EAST);
        return bar;
    }

    // ── Navigation ───────────────────────────────────────────────────────────

    private void showPanel(int index) {
        // Update active button styles
        for (int i = 0; i < navButtons.length; i++) {
            if (navButtons[i] == null) continue;
            if (i == index) {
                navButtons[i].setBackground(AppTheme.ACCENT);
                navButtons[i].setForeground(Color.WHITE);
            } else {
                navButtons[i].setBackground(AppTheme.BG_SIDEBAR);
                navButtons[i].setForeground(AppTheme.TEXT_MUTED);
            }
        }
        activeIndex = index;

        contentArea.removeAll();
        JPanel panel = switch (index) {
            case 0 -> new DashboardPanel();
            case 1 -> new SalesPanel();
            case 2 -> new ForecastPanel();
            case 3 -> new CustomerPanel();
            case 4 -> new ProductPanel();
            case 5 -> new ReportsPanel();
            default -> new DashboardPanel();
        };
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ── Clock ────────────────────────────────────────────────────────────────

    private void startClock() {
        Timer timer = new Timer(1000, e -> {
            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  HH:mm:ss"));
            clockLabel.setText(time + "  ");
        });
        timer.start();
    }
}

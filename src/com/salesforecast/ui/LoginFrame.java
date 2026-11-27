package com.salesforecast.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

public class LoginFrame extends JFrame {

    private static final Map<String, String[]> USERS = new HashMap<>();
    static {
        USERS.put("admin",  new String[]{"admin123",  "Admin"});
        USERS.put("vashu",  new String[]{"vashu123",  "Manager"});
        USERS.put("sarim",  new String[]{"sarim123",  "Analyst"});
        USERS.put("demo",   new String[]{"demo",      "Viewer"});
    }

    private JTextField userField;
    private JPasswordField passField;
    private JLabel statusLabel;

    public LoginFrame() {
        setTitle("NICO — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 540);
        setLocationRelativeTo(null);
        setResizable(false);
        setContentPane(buildUI());
    }

    private JPanel buildUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(AppTheme.BG_DARK);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppTheme.BG_CARD);
        card.setBorder(new EmptyBorder(40, 44, 40, 44));
        card.setPreferredSize(new Dimension(380, 460));

        // Logo / title
        JLabel logo = new JLabel("📊", SwingConstants.CENTER); // NICO
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        logo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("NICO", SwingConstants.CENTER);
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sales Forecasting & Customer Analytics", SwingConstants.CENTER);
        subtitle.setFont(AppTheme.FONT_SMALL);
        subtitle.setForeground(AppTheme.TEXT_MUTED);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel courseLabel = new JLabel("CSIT751 — Core Java  |  Ajay Rastogi", SwingConstants.CENTER);
        courseLabel.setFont(AppTheme.FONT_SMALL);
        courseLabel.setForeground(AppTheme.ACCENT);
        courseLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Fields
        JLabel userLbl = fieldLabel("Username");
        userField = AppTheme.styledField(20);
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel passLbl = fieldLabel("Password");
        passField = new JPasswordField(20);
        passField.setBackground(AppTheme.BG_DARK);
        passField.setForeground(AppTheme.TEXT_PRIMARY);
        passField.setCaretColor(AppTheme.TEXT_PRIMARY);
        passField.setFont(AppTheme.FONT_BODY);
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER_COLOR),
                new EmptyBorder(6, 10, 6, 10)));
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton loginBtn = AppTheme.primaryButton("  Sign In  ");
        loginBtn.setAlignmentX(CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(AppTheme.FONT_SMALL);
        statusLabel.setForeground(AppTheme.DANGER);
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Demo: admin / admin123", SwingConstants.CENTER);
        hint.setFont(AppTheme.FONT_SMALL);
        hint.setForeground(AppTheme.TEXT_MUTED);
        hint.setAlignmentX(CENTER_ALIGNMENT);

        loginBtn.addActionListener(e -> attemptLogin());
        passField.addActionListener(e -> attemptLogin());

        card.add(logo);
        card.add(Box.createVerticalStrut(6));
        card.add(title);
        card.add(Box.createVerticalStrut(2));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(4));
        card.add(courseLabel);
        card.add(Box.createVerticalStrut(28));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(userField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(passField);
        card.add(Box.createVerticalStrut(22));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(hint);

        root.add(card);
        return root;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_SMALL);
        l.setForeground(AppTheme.TEXT_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void attemptLogin() {
        String user = userField.getText().trim().toLowerCase();
        String pass = new String(passField.getPassword());
        if (USERS.containsKey(user) && USERS.get(user)[0].equals(pass)) {
            String role = USERS.get(user)[1];
            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame(user, role).setVisible(true));
        } else {
            statusLabel.setText("Invalid username or password.");
            passField.setText("");
            Toolkit.getDefaultToolkit().beep();
        }
    }
}

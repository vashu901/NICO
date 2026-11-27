package com.salesforecast.ui;

import javax.swing.*;

public class MainMenu {
    public static void main(String[] args) {
        // Apply FlatLaf-style dark defaults before any window opens
        AppTheme.applyGlobalDefaults();
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        AppTheme.applyGlobalDefaults(); // re-apply after LAF

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

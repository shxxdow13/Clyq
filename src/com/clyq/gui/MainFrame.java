package com.clyq.gui;

import com.clyq.core.DataManager;
import com.clyq.gui.ui.Theme;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    private final LoginPanel loginPanel;
    private final SignUpPanel signUpPanel;
    private DashboardPanel dashboardPanel;

    public MainFrame() {
        setTitle("Clyq");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(380, 620));
        setSize(1240, 820);
        setLocationRelativeTo(null);

        installLookAndFeel();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(Theme.BG);

        loginPanel = new LoginPanel(this);
        signUpPanel = new SignUpPanel(this);

        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(signUpPanel, "SIGNUP");
        add(mainPanel);

        setVisible(true);

        SwingUtilities.invokeLater(() -> {
            DataManager.getInstance();
            com.clyq.core.DataSeeder.seed();
            revalidate();
            repaint();
        });
    }

    private void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Label.font", Theme.BODY);
        UIManager.put("Button.font", Theme.BODY_MEDIUM);
        UIManager.put("TextField.font", Theme.BODY);
        UIManager.put("PasswordField.font", Theme.BODY);
        UIManager.put("TextArea.font", Theme.BODY);
        UIManager.put("ComboBox.font", Theme.BODY);
        UIManager.put("OptionPane.background", Theme.CARD);
        UIManager.put("OptionPane.messageForeground", Theme.TEXT);
        UIManager.put("Panel.background", Theme.BG);
        UIManager.put("ToolTip.background", Theme.TEXT);
        UIManager.put("ToolTip.foreground", Theme.CARD);
        UIManager.put("ToolTip.font", Theme.SMALL);
    }

    public void showLogin() {
        cardLayout.show(mainPanel, "LOGIN");
    }

    public void showSignUp() {
        cardLayout.show(mainPanel, "SIGNUP");
    }

    public void showDashboard() {
        if (dashboardPanel == null) {
            dashboardPanel = new DashboardPanel(this);
            mainPanel.add(dashboardPanel, "DASHBOARD");
        } else {
            dashboardPanel.refresh();
        }
        cardLayout.show(mainPanel, "DASHBOARD");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}

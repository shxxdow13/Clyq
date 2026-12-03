package com.clyq.gui;

import com.clyq.core.DataManager;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private LoginPanel loginPanel;
    private SignUpPanel signUpPanel;
    private DashboardPanel dashboardPanel;

    public MainFrame() {
        setTitle("Clyq");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true); 

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(com.clyq.gui.components.ModernTheme.BG_DARK);

        loginPanel = new LoginPanel(this);
        signUpPanel = new SignUpPanel(this);
        

        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(signUpPanel, "SIGNUP");

        add(mainPanel);

        
        SwingUtilities.invokeLater(() -> {
            DataManager.getInstance();
            com.clyq.core.DataSeeder.seed();
            revalidate();
            repaint();
        });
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
        SwingUtilities.invokeLater(() -> {
            new MainFrame();
        });
    }
}

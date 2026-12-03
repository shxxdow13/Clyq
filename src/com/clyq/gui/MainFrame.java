package com.clyq.gui;

import com.clyq.core.DataManager;
import com.clyq.core.DataSeeder;
import com.clyq.core.User;
import com.clyq.gui.screen.DashboardPanel;
import com.clyq.gui.screen.LoginPanel;
import com.clyq.gui.screen.SignUpPanel;
import com.clyq.gui.ui.AppIcon;
import com.clyq.gui.ui.Dialogs;
import com.clyq.gui.ui.Theme;
import com.clyq.net.NetClient;
import com.clyq.net.VoiceService;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

/**
 * The application window: Clyq branding in the title bar and taskbar, the
 * look-and-feel, the card layout for auth vs. the dashboard, and an optional
 * connection to the {@code ClyqServer} hub for live multi-user sync.
 */
public class MainFrame extends JFrame {
    private static final int DEFAULT_PORT = 5050;

    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    private final LoginPanel loginPanel;
    private final SignUpPanel signUpPanel;
    private DashboardPanel dashboardPanel;
    private final String[] launchArgs;

    public MainFrame(String[] args) {
        this.launchArgs = args == null ? new String[0] : args;
        setTitle("Clyq");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(380, 620));
        setSize(1240, 820);
        setLocationRelativeTo(null);
        AppIcon.install(this);

        installLookAndFeel();

        connectToHubIfConfigured(launchArgs);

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
            DataSeeder.seed();
            revalidate();
            repaint();
            autoLoginIfRequested(args);
        });

        // Release the microphone and notify the hub when the window closes.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                VoiceService.get().shutdown();
                NetClient.get().disconnect();
            }
        });
    }

    /** Connects to the hub when {@code --server host:port} or clyq.properties says so. */
    private void connectToHubIfConfigured(String[] args) {
        String address = null;
        for (int i = 0; i < args.length; i++) {
            if ("--server".equalsIgnoreCase(args[i])) {
                address = i + 1 < args.length && !args[i + 1].startsWith("--") ? args[i + 1] : "localhost";
            }
        }
        if (address == null) {
            address = readConfiguredServer();
        }
        if (address == null) {
            return;
        }
        String host = address;
        int port = DEFAULT_PORT;
        int colon = address.lastIndexOf(':');
        if (colon > 0) {
            host = address.substring(0, colon);
            try {
                port = Integer.parseInt(address.substring(colon + 1));
            } catch (NumberFormatException ignored) {
            }
        }
        boolean online = NetClient.get().connect(host, port);
        if (online) {
            NetClient.get().setStateListener(new NetClient.ConnectionState() {
                @Override
                public void onConnected() {
                }

                @Override
                public void onDisconnected(String reason) {
                    SwingUtilities.invokeLater(() -> Dialogs.alert(MainFrame.this,
                            "Disconnected", "The campus hub went offline (" + reason
                                    + "). Clyq continues in offline mode."));
                }
            });
        }
    }

    /** Signs in automatically when launched with {@code --user email:password}
     *  (used for demos and for opening two members side by side). */
    private void autoLoginIfRequested(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if ("--user".equalsIgnoreCase(args[i])) {
                String[] parts = args[i + 1].split(":", 2);
                if (parts.length != 2) {
                    return;
                }
                String email = parts[0];
                String password = parts[1];
                new SwingWorker<User, Void>() {
                    @Override
                    protected User doInBackground() {
                        return com.clyq.net.Auth.login(email, password);
                    }

                    @Override
                    protected void done() {
                        try {
                            if (get() != null) {
                                showDashboard();
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }.execute();
                return;
            }
        }
    }

    private String readConfiguredServer() {
        File file = new File("clyq.properties");
        if (!file.exists()) {
            return null;
        }
        try (InputStream in = new FileInputStream(file)) {
            Properties props = new Properties();
            props.load(in);
            String server = props.getProperty("server");
            return server == null || server.isBlank() ? null : server.trim();
        } catch (Exception e) {
            return null;
        }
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
        SwingUtilities.invokeLater(() -> new MainFrame(args));
    }
}
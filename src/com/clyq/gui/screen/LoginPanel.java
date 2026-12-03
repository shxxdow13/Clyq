package com.clyq.gui.screen;

import com.clyq.gui.MainFrame;

import com.clyq.core.DataManager;
import com.clyq.core.User;
import com.clyq.net.Auth;
import com.clyq.net.NetClient;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LoginPanel extends JPanel {
    private final MainFrame mainFrame;
    private final Field emailField;
    private final PasswordField passwordField;
    private final JLabel statusLabel;
    private final List<Component> controls = new ArrayList<>();
    private final Button loginButton;

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SOFT);

        Surface card = AuthShell.card();
        card.setMaximumSize(new Dimension(460, Integer.MAX_VALUE));

        JPanel content = UI.vbox(0);
        content.setOpaque(false);

        Brand brand = new Brand(30, true);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(brand);
        content.add(UI.gap(24));

        JLabel title = UI.label("Welcome back.", Theme.DISPLAY_2, Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(UI.gap(6));

        JLabel subtitle = UI.label("Sign in to pick up where you left off.", Theme.BODY, Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(subtitle);
        content.add(UI.gap(24));

        JLabel emailLabel = UI.label("Email", Theme.SMALL_MEDIUM, Theme.TEXT);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(emailLabel);
        content.add(UI.gap(7));

        emailField = new Field("you@university.edu", Icon.Glyph.MAIL);
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        content.add(emailField);
        content.add(UI.gap(16));

        JLabel passwordLabel = UI.label("Password", Theme.SMALL_MEDIUM, Theme.TEXT);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(passwordLabel);
        content.add(UI.gap(7));

        passwordField = new PasswordField("Your password");
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        passwordField.addActionListener(e -> login());
        emailField.addActionListener(e -> passwordField.requestFocusInWindow());
        content.add(passwordField);
        content.add(UI.gap(18));

        loginButton = new Button("Sign in", Button.Variant.PRIMARY);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.addActionListener(e -> login());
        content.add(loginButton);
        content.add(UI.gap(10));

        Button signUpButton = new Button("Create an account", Button.Variant.SECONDARY);
        signUpButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        signUpButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        signUpButton.addActionListener(e -> mainFrame.showSignUp());
        content.add(signUpButton);
        content.add(UI.gap(12));

        statusLabel = UI.label(" ", Theme.SMALL, Theme.RED);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setHorizontalAlignment(SwingConstants.LEFT);
        content.add(statusLabel);
        content.add(UI.gap(14));

        Surface demo = new Surface(Theme.BG_SOFT, Theme.RADIUS_M);
        demo.setLayout(new BorderLayout(12, 0));
        demo.setBorder(new EmptyBorder(12, 14, 12, 12));
        JPanel demoCopy = UI.vbox(2);
        demoCopy.add(UI.label("Just exploring?", Theme.SMALL_MEDIUM, Theme.TEXT));
        demoCopy.add(UI.label(NetClient.get().isConnected()
                ? "Signed in through the campus hub."
                : "Use the seeded campus account.", Theme.FOOTNOTE, Theme.TEXT_SECONDARY));
        demo.add(demoCopy, BorderLayout.CENTER);
        Button demoButton = new Button("Try demo", Button.Variant.SOFT).compact(true);
        demoButton.addActionListener(e -> {
            emailField.setText("aarav@bits-dubai.ac.ae");
            passwordField.setText("pass123");
            login();
        });
        demo.add(demoButton, BorderLayout.EAST);
        content.add(demo);
        content.add(UI.gap(14));

        JLabel hint = UI.label("Demo password: pass123", Theme.FOOTNOTE, Theme.TEXT_TERTIARY);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(hint);

        card.add(content, BorderLayout.CENTER);
        controls.add(emailField);
        controls.add(passwordField);
        controls.add(loginButton);

        AuthShell shell = new AuthShell();
        shell.form(card);
        add(shell, BorderLayout.CENTER);
    }

    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            emailField.invalid(email.isEmpty());
            passwordField.invalid(password.isEmpty());
            statusLabel.setForeground(Theme.RED);
            statusLabel.setText("Enter your email and password to continue.");
            return;
        }

        emailField.invalid(false);
        passwordField.invalid(false);
        setControlsEnabled(false);
        statusLabel.setForeground(Theme.ACCENT);
        statusLabel.setText("Signing you in...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                Thread.sleep(350);
                return Auth.login(email, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        statusLabel.setForeground(Theme.GREEN);
                        statusLabel.setText("Welcome back.");
                        mainFrame.showDashboard();
                    } else {
                        statusLabel.setForeground(Theme.RED);
                        statusLabel.setText("That email and password don't match.");
                        setControlsEnabled(true);
                        passwordField.requestFocusInWindow();
                    }
                } catch (Exception ex) {
                    statusLabel.setForeground(Theme.RED);
                    statusLabel.setText("Something went wrong. Please try again.");
                    setControlsEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void setControlsEnabled(boolean enabled) {
        for (Component control : controls) {
            control.setEnabled(enabled);
        }
        emailField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        loginButton.setText(enabled ? "Sign in" : "Signing in...");
        revalidate();
        repaint();
    }
}


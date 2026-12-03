package com.clyq.gui;

import com.clyq.core.*;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import java.awt.*;

public class SignUpPanel extends JPanel {
    private final MainFrame mainFrame;
    private final Field nameField;
    private final Field emailField;
    private final PasswordField passwordField;
    private final PasswordField confirmPasswordField;
    private final SegmentedControl userType;
    private final JLabel statusLabel;

    public SignUpPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SOFT);

        Surface card = AuthShell.card();
        card.setMaximumSize(new Dimension(470, Integer.MAX_VALUE));

        JPanel content = UI.vbox(0);
        content.setOpaque(false);

        Brand brand = new Brand(30, true);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(brand);
        content.add(UI.gap(20));

        JLabel title = UI.label("Create your account.", Theme.DISPLAY_2, Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(UI.gap(6));

        JLabel subtitle = UI.label("Join the Clyq campus community.", Theme.BODY, Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(subtitle);
        content.add(UI.gap(22));

        content.add(fieldLabel("Full name"));
        nameField = new Field("Your full name", Icon.Glyph.PERSON);
        stretch(nameField);
        content.add(nameField);
        content.add(UI.gap(14));

        content.add(fieldLabel("Email"));
        emailField = new Field("you@university.edu", Icon.Glyph.MAIL);
        stretch(emailField);
        content.add(emailField);
        content.add(UI.gap(14));

        content.add(fieldLabel("I am a"));
        userType = new SegmentedControl("Student", "Teacher", "Alumni");
        userType.setAlignmentX(Component.LEFT_ALIGNMENT);
        userType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        content.add(userType);
        content.add(UI.gap(14));

        content.add(fieldLabel("Password"));
        passwordField = new PasswordField("At least 6 characters");
        stretch(passwordField);
        content.add(passwordField);
        content.add(UI.gap(14));

        content.add(fieldLabel("Confirm password"));
        confirmPasswordField = new PasswordField("Repeat your password");
        stretch(confirmPasswordField);
        confirmPasswordField.addActionListener(e -> handleSignUp());
        content.add(confirmPasswordField);
        content.add(UI.gap(18));

        Button signUpButton = new Button("Create account", Button.Variant.PRIMARY);
        signUpButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        signUpButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        signUpButton.addActionListener(e -> handleSignUp());
        content.add(signUpButton);
        content.add(UI.gap(10));

        Button backButton = new Button("I already have an account", Button.Variant.SECONDARY);
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        backButton.addActionListener(e -> mainFrame.showLogin());
        content.add(backButton);
        content.add(UI.gap(12));

        statusLabel = UI.label(" ", Theme.SMALL, Theme.RED);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setHorizontalAlignment(SwingConstants.LEFT);
        content.add(statusLabel);

        card.add(content, BorderLayout.CENTER);
        AuthShell shell = new AuthShell();
        shell.form(card);
        add(shell, BorderLayout.CENTER);
    }

    private JLabel fieldLabel(String text) {
        JLabel label = UI.label(text, Theme.SMALL_MEDIUM, Theme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        return label;
    }

    private void stretch(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
    }

    private void handleSignUp() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String type = switch (userType.getSelectedValue()) {
            case "Teacher" -> "TEACHER";
            case "Alumni" -> "ALUMNI";
            default -> "STUDENT";
        };

        nameField.invalid(name.isEmpty());
        emailField.invalid(email.isEmpty() || !email.contains("@"));
        passwordField.invalid(password.length() < 6);
        confirmPasswordField.invalid(!password.equals(confirmPassword));

        if (name.isEmpty() || email.isEmpty()) {
            error("Please complete every field.");
            return;
        }
        if (!email.contains("@")) {
            error("That email address doesn't look right.");
            return;
        }
        if (password.length() < 6) {
            error("Use at least 6 characters for your password.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            error("Those passwords don't match.");
            return;
        }
        for (User user : DataManager.getInstance().getUsers()) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                emailField.invalid(true);
                error("That email is already registered.");
                return;
            }
        }

        User newUser = UserFactory.createUser(type, "U" + System.currentTimeMillis(), name, email, password);
        if (newUser == null) {
            error("We couldn't create your account. Please try again.");
            return;
        }

        DataManager.getInstance().addUser(newUser);
        statusLabel.setForeground(Theme.GREEN);
        statusLabel.setText("Account created. Taking you in...");

        Timer timer = new Timer(750, e -> {
            DataManager.getInstance().setCurrentUser(newUser);
            mainFrame.showDashboard();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void error(String message) {
        statusLabel.setForeground(Theme.RED);
        statusLabel.setText(message);
    }
}

package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/** Small, themed modal sheets that replace the default Java dialogs. */
public final class Dialogs {
    private Dialogs() {
    }

    public static String prompt(Component parent, String title, String subtitle,
            String initial, String placeholder) {
        String[] result = form(parent, title, subtitle, new String[] { "" },
                new String[] { placeholder }, new String[] { initial == null ? "" : initial });
        return result == null ? null : result[0];
    }

    public static String[] form(Component parent, String title, String subtitle,
            String[] labels, String[] placeholders, String[] initial) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(Theme.CARD);
        shell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.SEPARATOR_STRONG, 1),
                new EmptyBorder(22, 24, 20, 24)));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel copy = UI.vbox(3);
        copy.add(UI.label(title, Theme.TITLE, Theme.TEXT));
        if (subtitle != null && !subtitle.isBlank()) {
            copy.add(UI.label(subtitle, Theme.SMALL, Theme.TEXT_SECONDARY));
        }
        header.add(copy, BorderLayout.CENTER);
        Button close = new Button("", Button.Variant.GHOST, Icon.Glyph.CLOSE).compact(true);
        close.setBorder(new EmptyBorder(6, 8, 6, 8));
        close.addActionListener(e -> dialog.dispose());
        header.add(close, BorderLayout.EAST);
        shell.add(header, BorderLayout.NORTH);

        JPanel fields = UI.vbox(0);
        fields.setBorder(new EmptyBorder(18, 0, 6, 0));
        Field[] inputs = new Field[labels.length];
        for (int i = 0; i < labels.length; i++) {
            if (labels[i] != null && !labels[i].isBlank()) {
                JLabel label = UI.label(labels[i], Theme.SMALL_MEDIUM, Theme.TEXT);
                label.setAlignmentX(Component.LEFT_ALIGNMENT);
                label.setBorder(new EmptyBorder(0, 0, 6, 0));
                fields.add(label);
            }
            Field input = new Field(placeholders != null && i < placeholders.length ? placeholders[i] : null);
            input.setText(initial != null && i < initial.length && initial[i] != null ? initial[i] : "");
            input.setAlignmentX(Component.LEFT_ALIGNMENT);
            input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            fields.add(input);
            fields.add(UI.gap(14));
            inputs[i] = input;
        }
        shell.add(fields, BorderLayout.CENTER);

        JPanel buttons = UI.hboxRight(8);
        Button cancel = new Button("Cancel", Button.Variant.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        Button save = new Button("Save", Button.Variant.PRIMARY);
        buttons.add(cancel);
        buttons.add(save);
        shell.add(buttons, BorderLayout.SOUTH);

        String[] result = { null };
        Runnable submit = () -> {
            String[] values = new String[inputs.length];
            for (int i = 0; i < inputs.length; i++) {
                values[i] = inputs[i].getText().trim();
            }
            result[0] = String.join("\u0000", values);
            dialog.dispose();
        };
        save.addActionListener(e -> submit.run());
        for (int i = 0; i < inputs.length; i++) {
            if (i == inputs.length - 1) {
                inputs[i].addActionListener(e -> submit.run());
            }
        }
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.getRootPane().setDefaultButton(save);

        dialog.setContentPane(shell);
        dialog.pack();
        int width = Math.max(380, Math.min(460, dialog.getPreferredSize().width));
        dialog.setSize(width, dialog.getPreferredSize().height);
        dialog.setLocationRelativeTo(parent);
        SwingUtilities.invokeLater(() -> {
            if (inputs.length > 0) {
                inputs[0].requestFocusInWindow();
            }
        });
        dialog.setVisible(true);

        if (result[0] == null) {
            return null;
        }
        return result[0].split("\u0000", -1);
    }

    public static boolean confirm(Component parent, String title, String message, String confirmText, boolean danger) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        JPanel shell = new JPanel(new BorderLayout(0, 16));
        shell.setBackground(Theme.CARD);
        shell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.SEPARATOR_STRONG, 1),
                new EmptyBorder(24, 24, 20, 24)));

        JPanel copy = UI.vbox(6);
        copy.add(UI.label(title, Theme.HEADLINE, Theme.TEXT));
        WrapLabel body = new WrapLabel(message).fixedWidth(340);
        copy.add(body);
        shell.add(copy, BorderLayout.CENTER);

        JPanel buttons = UI.hboxRight(8);
        Button cancel = new Button("Cancel", Button.Variant.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        Button ok = new Button(confirmText, danger ? Button.Variant.DANGER : Button.Variant.PRIMARY);
        buttons.add(cancel);
        buttons.add(ok);
        shell.add(buttons, BorderLayout.SOUTH);

        boolean[] confirmed = { false };
        ok.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.setContentPane(shell);
        dialog.pack();
        dialog.setSize(Math.max(360, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return confirmed[0];
    }

    public static void alert(Component parent, String title, String message) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        JPanel shell = new JPanel(new BorderLayout(0, 16));
        shell.setBackground(Theme.CARD);
        shell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.SEPARATOR_STRONG, 1),
                new EmptyBorder(24, 24, 20, 24)));
        JPanel copy = UI.vbox(6);
        copy.add(UI.label(title, Theme.HEADLINE, Theme.TEXT));
        WrapLabel body = new WrapLabel(message).fixedWidth(330);
        copy.add(body);
        shell.add(copy, BorderLayout.CENTER);
        Button ok = new Button("Done", Button.Variant.PRIMARY);
        ok.addActionListener(e -> dialog.dispose());
        JPanel buttons = UI.hboxRight(0);
        buttons.add(ok);
        shell.add(buttons, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setContentPane(shell);
        dialog.pack();
        dialog.setSize(Math.max(360, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}

package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.Arrays;

/** Small layout and typography helpers used by the screen implementations. */
public final class UI {
    private UI() {
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JLabel title(String text) {
        return label(text, Theme.TITLE, Theme.TEXT);
    }

    public static JLabel subtitle(String text) {
        return label(text, Theme.BODY, Theme.TEXT_SECONDARY);
    }

    // --- Layout builders ---
    public static JPanel vbox(int gap) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        if (gap > 0) {
            panel.setBorder(new EmptyBorder(0, 0, 0, 0));
        }
        return panel;
    }

    public static JPanel hbox(int gap) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel hboxRight(int gap) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, gap, 0));
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel border(int gap) {
        JPanel panel = new JPanel(new BorderLayout(gap, gap));
        panel.setOpaque(false);
        return panel;
    }

    public static Component gap(int height) {
        return Box.createRigidArea(new Dimension(1, height));
    }

    public static Component hgap(int width) {
        return Box.createRigidArea(new Dimension(width, 1));
    }

    public static void fillWidth(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
    }

    /** Pins a component to the top so BorderLayout regions do not stretch it. */
    public static JPanel pinNorth(JComponent component) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(component, BorderLayout.NORTH);
        return wrap;
    }

    /** Wraps a component with padding. */
    public static JPanel padded(JComponent component, int top, int left, int bottom, int right) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(top, left, bottom, right));
        wrap.add(component, BorderLayout.CENTER);
        return wrap;
    }

    /** Standard elevated card with hairline border. */
    public static Surface card() {
        return new Surface(Theme.CARD, Theme.RADIUS_L).hairline(true);
    }

    /** Elevated card with shadow. */
    public static Surface elevatedCard() {
        return new Surface(Theme.CARD, Theme.RADIUS_L).elevation(Theme.ELEVATION_2);
    }

    /** Soft background card (no border, subtle bg). */
    public static Surface softCard() {
        return new Surface(Theme.BG_SOFT, Theme.RADIUS_L);
    }

    /** Filled accent tile for icons. */
    public static Surface iconTile(Icon.Glyph glyph, Color tint, Color ink, int size) {
        Surface tile = new Surface(tint, Theme.RADIUS_M);
        tile.setLayout(new GridBagLayout());
        tile.setPreferredSize(new Dimension(size, size));
        tile.setMinimumSize(new Dimension(size, size));
        tile.setMaximumSize(new Dimension(size, size));
        tile.add(new GlyphView(glyph, Math.round(size * 0.46f), ink));
        return tile;
    }

    public static void onDocumentChange(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    // --- Stats ---
    public static JPanel stat(String value, String label, Icon.Glyph glyph, Color tint, Color ink) {
        Surface card = card();
        card.setLayout(new BorderLayout(12, 8));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setMinimumSize(new Dimension(150, 100));
        card.add(iconTile(glyph, tint, ink, 36), BorderLayout.WEST);
        JPanel text = vbox(2);
        text.add(label(value, Theme.TITLE, Theme.TEXT));
        text.add(label(label, Theme.SMALL, Theme.TEXT_SECONDARY));
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    // --- Empty states ---
    public static JPanel emptyState(Icon.Glyph glyph, String title, String body) {
        JPanel panel = vbox(10);
        panel.setBorder(new EmptyBorder(56, 28, 56, 28));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        Surface tile = iconTile(glyph, Theme.HOVER, Theme.TEXT_TERTIARY, 56);
        tile.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(tile);
        panel.add(gap(8));
        WrapLabel titleLabel = new WrapLabel(title);
        titleLabel.font(Theme.HEADLINE);
        titleLabel.color(Theme.TEXT);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        WrapLabel bodyLabel = new WrapLabel(body);
        bodyLabel.font(Theme.BODY);
        bodyLabel.color(Theme.TEXT_SECONDARY);
        bodyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        bodyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(bodyLabel);
        return panel;
    }

    // --- Dividers ---
    public static JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.SEPARATOR_HAIRLINE);
        sep.setBorder(new EmptyBorder(0, 0, 0, 0));
        return sep;
    }

    public static JSeparator dividerThick() {
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.SEPARATOR);
        sep.setBorder(new EmptyBorder(0, 0, 0, 0));
        return sep;
    }

    // --- Section headers ---
    public static JPanel sectionHeader(String title) {
        return sectionHeader(title, null, null);
    }

    public static JPanel sectionHeader(String title, String actionText, Runnable action) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(label(title, Theme.HEADLINE, Theme.TEXT), BorderLayout.WEST);
        if (action != null && actionText != null) {
            JButton button = new Button(actionText, Button.Variant.GHOST).compact(true);
            button.addActionListener(e -> action.run());
            row.add(button, BorderLayout.EAST);
        }
        return row;
    }

    // --- List item helpers ---
    public static Surface listItem() {
        return new Surface(Theme.CARD, Theme.RADIUS_M).hairline(true);
    }

    public static void styleError(JLabel label) {
        label.setForeground(Theme.RED);
        label.setFont(Theme.SMALL);
    }

    public static java.util.List<String> list(String... values) {
        return Arrays.asList(values);
    }

    public static String firstName(String name) {
        if (name == null || name.isBlank()) {
            return "there";
        }
        return name.trim().split("\\s+")[0];
    }
}
package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/** A calm, rounded input field that matches the Clyq design language. */
public class Field extends JTextField {
    private String placeholder;
    private Icon.Glyph glyph;
    private int radius = Theme.RADIUS_M;
    private boolean invalid;

    public Field(String placeholder) {
        this(placeholder, null);
    }

    public Field(String placeholder, Icon.Glyph glyph) {
        super();
        this.placeholder = placeholder;
        this.glyph = glyph;
        setOpaque(false);
        setFont(Theme.BODY);
        setForeground(Theme.TEXT);
        setCaretColor(Theme.ACCENT);
        setSelectionColor(Theme.ACCENT_SOFT);
        setSelectedTextColor(Theme.TEXT);
        setBorder(new EmptyBorder(11, glyph == null ? 16 : 44, 11, 16));
        setBackground(Theme.CARD);

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    public Field placeholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
        return this;
    }

    public Field glyph(Icon.Glyph glyph) {
        this.glyph = glyph;
        setBorder(new EmptyBorder(11, glyph == null ? 16 : 44, 11, 16));
        repaint();
        return this;
    }

    public Field radius(int radius) {
        this.radius = radius;
        repaint();
        return this;
    }

    public Field invalid(boolean invalid) {
        this.invalid = invalid;
        repaint();
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        return new Dimension(size.width, Math.max(44, size.height));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Theme.quality(graphics);
        int w = getWidth();
        int h = getHeight();
        Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, radius, radius);

        // Background
        g.setColor(isEditable() && isEnabled() ? Theme.CARD : Theme.BG_SOFT);
        g.fill(shape);

        // Border with subtle glow on focus
        Color border;
        float strokeWidth;
        if (invalid) {
            border = Theme.RED;
            strokeWidth = 1.6f;
        } else if (hasFocus()) {
            border = Theme.ACCENT;
            strokeWidth = 1.8f;
        } else {
            border = Theme.SEPARATOR_STRONG;
            strokeWidth = 1f;
        }
        g.setColor(border);
        g.setStroke(new BasicStroke(strokeWidth));
        g.draw(shape);

        // Focus glow (subtle outer ring)
        if (hasFocus() && isEnabled() && !invalid) {
            g.setColor(Theme.alpha(Theme.ACCENT, 40));
            g.setStroke(new BasicStroke(3f));
            g.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3, h - 3, radius, radius));
        }

        // Leading icon
        if (glyph != null) {
            int iconSize = 18;
            Icon.paint(g, glyph, 15, (h - iconSize) / 2, iconSize,
                    hasFocus() ? Theme.ACCENT : (invalid ? Theme.RED : Theme.TEXT_TERTIARY), false);
        }

        g.dispose();
        super.paintComponent(graphics);

        // Placeholder (drawn after text so it doesn't interfere with selection)
        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty() && !hasFocus()) {
            Graphics2D p = Theme.quality(graphics);
            p.setFont(getFont());
            p.setColor(Theme.TEXT_TERTIARY);
            Insets in = getInsets();
            FontMetrics fm = p.getFontMetrics();
            int baseline = (h - fm.getHeight()) / 2 + fm.getAscent();
            p.drawString(placeholder, in.left, baseline);
            p.dispose();
        }
    }
}
package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** A rounded, optionally elevated surface used for cards, sidebars and sheets. */
public class Surface extends JPanel {
    private int radius = Theme.RADIUS_L;
    private Color borderColor;
    private int elevation = Theme.ELEVATION_0;
    private boolean hairline = false;
    private Color overlayColor; // for pressed/active states

    public Surface() {
        this(Theme.CARD, Theme.RADIUS_L);
    }

    public Surface(int radius) {
        setOpaque(false);
        this.radius = radius;
        setBackground(Theme.CARD);
    }

    public Surface(Color background, int radius) {
        this(radius);
        setBackground(background);
    }

    public Surface radius(int radius) {
        this.radius = radius;
        repaint();
        return this;
    }

    public Surface border(Color color) {
        this.borderColor = color;
        repaint();
        return this;
    }

    public Surface hairline(boolean hairline) {
        this.hairline = hairline;
        if (hairline && borderColor == null) {
            this.borderColor = Theme.SEPARATOR_HAIRLINE;
        }
        repaint();
        return this;
    }

    /** Sets elevation level (0-4) for layered shadows. */
    public Surface elevation(int elevation) {
        this.elevation = Math.max(0, Math.min(4, elevation));
        repaint();
        return this;
    }

    public Surface shadow(boolean shadow) {
        this.elevation = shadow ? Theme.ELEVATION_2 : Theme.ELEVATION_0;
        repaint();
        return this;
    }

    /** Overlay tint (e.g., for pressed state). */
    public Surface overlay(Color color) {
        this.overlayColor = color;
        repaint();
        return this;
    }

    public Surface pad(int top, int left, int bottom, int right) {
        setBorder(new EmptyBorder(top, left, bottom, right));
        return this;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Theme.quality(graphics);
        int w = getWidth();
        int h = getHeight();
        int inset = elevation > 0 ? 1 : 0;
        Shape shape = new RoundRectangle2D.Float(inset, inset, w - inset * 2 - 1, h - inset * 2 - 1, radius, radius);

        if (elevation > 0) {
            Theme.shadow(g, shape, elevation);
        }

        // Fill background
        g.setColor(getBackground());
        g.fill(shape);

        // Optional overlay (pressed/active state)
        if (overlayColor != null && overlayColor.getAlpha() > 0) {
            g.setColor(overlayColor);
            g.fill(shape);
        }

        // Hairline border (inside the radius)
        if (hairline || borderColor != null) {
            Color bc = borderColor != null ? borderColor : Theme.SEPARATOR_HAIRLINE;
            g.setColor(bc);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Float(inset + 0.5f, inset + 0.5f, w - inset * 2 - 2,
                    h - inset * 2 - 2, radius, radius));
        }
        g.dispose();
    }
}
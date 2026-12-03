package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** A small rounded status label, e.g. "Following", "Council", "New". */
public class Pill extends JLabel {
    private Color background;
    private Color foreground;
    private int radius = 999;
    private boolean outline;

    public Pill(String text, Color foreground, Color background) {
        super(text);
        this.foreground = foreground;
        this.background = background;
        setFont(Theme.SMALL_MEDIUM);
        setForeground(foreground);
        setBorder(new EmptyBorder(3, 10, 4, 10));
        setOpaque(false);
    }

    public Pill outline(boolean outline) {
        this.outline = outline;
        repaint();
        return this;
    }

    public Pill radius(int radius) {
        this.radius = radius;
        repaint();
        return this;
    }

    public Pill colors(Color foreground, Color background) {
        this.foreground = foreground;
        this.background = background;
        setForeground(foreground);
        repaint();
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 2, Math.max(24, d.height));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Theme.quality(graphics);
        Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, radius, radius);
        if (outline) {
            g.setColor(background);
            g.setStroke(new BasicStroke(1f));
            g.draw(shape);
        } else {
            g.setColor(background);
            g.fill(shape);
        }
        g.dispose();
        super.paintComponent(graphics);
    }
}

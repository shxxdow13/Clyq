package com.clyq.gui.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Random;

/** Circular initials avatar with an optional presence dot. */
public class Avatar extends JComponent {
    private String initials = "?";
    private Color base = Theme.ACCENT;
    private int dot = -1;
    private boolean square;

    public Avatar(String name, int size) {
        this(name, size, false);
    }

    public Avatar(String name, int size, boolean square) {
        this.square = square;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
        setSize(size, size);
        setSeed(name);
    }

    public Avatar seed(String name) {
        setSeed(name);
        return this;
    }

    private void setSeed(String name) {
        this.initials = Theme.initials(name);
        Color[] palette = {Theme.ACCENT, Theme.INDIGO, Theme.PURPLE, Theme.PINK, Theme.ORANGE, Theme.TEAL, Theme.GREEN};
        int hash = name == null ? 0 : Math.abs(name.hashCode());
        this.base = palette[hash % palette.length];
        repaint();
    }

    public Avatar dot(int color) {
        this.dot = color;
        repaint();
        return this;
    }

    public Avatar online(boolean online) {
        this.dot = online ? 0 : -1;
        repaint();
        return this;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Theme.quality(graphics);
        int size = Math.min(getWidth(), getHeight());
        int pad = dot >= 0 ? 3 : 1;
        int inner = size - pad * 2;
        Shape shape = square
                ? new java.awt.geom.RoundRectangle2D.Float(pad, pad, inner, inner, inner * 0.3f, inner * 0.3f)
                : new Ellipse2D.Float(pad, pad, inner, inner);

        g.setPaint(new GradientPaint(0, pad, Theme.blend(base, Color.WHITE, 0.22f), 0, pad + inner,
                Theme.blend(base, Color.BLACK, 0.08f)));
        g.fill(shape);
        g.setColor(Theme.alpha(Color.WHITE, 26));
        g.draw(shape);

        g.setFont(Theme.font(Theme.SUBHEAD, Math.max(10, (int) (inner * 0.36))));
        g.setColor(Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        int x = pad + (inner - fm.stringWidth(initials)) / 2;
        int y = pad + (inner - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(initials, x, y);

        if (dot >= 0) {
            int d = Math.max(8, size / 4);
            Color dotColor = dot == 0 ? Theme.GREEN : new Color(dot);
            g.setColor(Theme.CARD);
            g.fill(new Ellipse2D.Float(size - d - 1, size - d - 1, d, d));
            g.setColor(dotColor);
            g.fill(new Ellipse2D.Float(size - d + 1, size - d + 1, d - 2, d - 2));
        }
        g.dispose();
    }

    public static Avatar random(String name, int size) {
        return new Avatar(name, size);
    }

    public static Color tintFor(String seed) {
        Random random = new Random(seed == null ? 0 : seed.hashCode());
        return new Color(0.78f + random.nextFloat() * 0.18f,
                0.82f + random.nextFloat() * 0.14f,
                0.86f + random.nextFloat() * 0.12f);
    }
}

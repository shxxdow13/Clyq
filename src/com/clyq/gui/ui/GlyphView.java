package com.clyq.gui.ui;

import javax.swing.*;
import java.awt.*;

/** A small vector glyph rendered as a component. */
public class GlyphView extends JComponent {
    private final Icon.Glyph glyph;
    private final int size;
    private Color color;

    public GlyphView(Icon.Glyph glyph, int size, Color color) {
        this.glyph = glyph;
        this.size = size;
        this.color = color;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    public void setColor(Color color) {
        this.color = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Theme.quality(graphics);
        int actual = Math.min(size, Math.min(getWidth(), getHeight()));
        Icon.paint(g, glyph, (getWidth() - actual) / 2, (getHeight() - actual) / 2, actual, color, false);
        g.dispose();
    }
}

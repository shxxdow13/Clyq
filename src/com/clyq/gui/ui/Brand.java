package com.clyq.gui.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;

/** The Clyq mark and wordmark. */
public class Brand extends JPanel {
    private final boolean wordmark;
    private final int markSize;
    private final JLabel word;

    public Brand(int markSize, boolean wordmark) {
        this.markSize = markSize;
        this.wordmark = wordmark;
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.LEFT, wordmark ? 10 : 0, 0));
        add(new Mark(markSize));
        word = UI.label("Clyq", Theme.font(Theme.DISPLAY_2, 24), Theme.TEXT);
        if (wordmark) {
            add(word);
        }
    }

    public void compact(boolean compact) {
        word.setVisible(!compact && wordmark);
        revalidate();
        repaint();
    }

    public Brand ink(Color color) {
        word.setForeground(color);
        return this;
    }

    private static final class Mark extends JComponent {
        private final int size;

        private Mark(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Theme.quality(graphics);
            int s = Math.min(size, Math.min(getWidth(), getHeight()));
            int x = (getWidth() - s) / 2;
            int y = (getHeight() - s) / 2;
            Shape tile = new RoundRectangle2D.Float(x, y, s, s, s * 0.32f, s * 0.32f);
            g.setPaint(new GradientPaint(x, y, new Color(0x3CA2FF), x + s, y + s, new Color(0x0066E6)));
            g.fill(tile);
            g.setColor(Theme.alpha(Color.WHITE, 34));
            g.draw(tile);

            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(s * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            float pad = s * 0.28f;
            g.draw(new Arc2D.Float(x + pad, y + pad, s - pad * 2, s - pad * 2, 48, 264, Arc2D.OPEN));
            g.fillOval(Math.round(x + s * 0.685f), Math.round(y + s * 0.285f),
                    Math.round(s * 0.075f), Math.round(s * 0.075f));
            g.dispose();
        }
    }
}

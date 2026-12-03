package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Scroll helpers with slim, unobtrusive scrollbars. */
public final class Scroll {
    private Scroll() {
    }

    public static JScrollPane of(Component view) {
        JScrollPane pane = new JScrollPane(new Column(view));
        style(pane);
        return pane;
    }

    public static void style(JScrollPane pane) {
        pane.setBorder(null);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        pane.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        pane.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        pane.getVerticalScrollBar().setOpaque(false);
    }

    private static final class SlimScrollBarUI extends BasicScrollBarUI {
        private boolean thumbRollover = false;

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // No track - completely invisible
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle bounds) {
            if (bounds.width <= 0 || bounds.height <= 0 || !isThumbRollover()) {
                // Only show thumb on hover or drag
                if (!isDragging) return;
            }
            Graphics2D g2 = Theme.quality(g);
            int width = 5;
            int x = bounds.x + (bounds.width - width) / 2;
            int h = Math.max(32, bounds.height - 4);
            int y = bounds.y + 2 + (bounds.height - 4 - h) / 2;
            g2.setColor(Theme.alpha(Theme.TEXT_TERTIARY, isDragging ? 160 : 120));
            g2.fill(new RoundRectangle2D.Float(x, y, width, h, width, width));
            g2.dispose();
        }

        @Override
        public boolean isThumbRollover() {
            return thumbRollover;
        }

        @Override
        public void setThumbRollover(boolean active) {
            boolean old = thumbRollover;
            thumbRollover = active;
            if (old != active) {
                scrollbar.repaint();
            }
        }

        @Override
        protected Dimension getMinimumThumbSize() {
            return new Dimension(5, 32);
        }

        @Override
        protected void installListeners() {
            super.installListeners();
            scrollbar.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                @Override
                public void mouseMoved(java.awt.event.MouseEvent e) {
                    setThumbRollover(thumbRect.contains(e.getPoint()));
                }
            });
            scrollbar.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    setThumbRollover(false);
                }
            });
        }
    }

    /**
     * Hosts arbitrary content and always matches the viewport width, so lists
     * reflow instead of overflowing horizontally on narrow windows.
     */
    private static final class Column extends JPanel implements Scrollable {
        private Column(Component view) {
            super(new BorderLayout());
            setOpaque(false);
            add(view, BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 80;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
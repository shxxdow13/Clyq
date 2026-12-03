package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** A refined, Apple-style button with five visual weights and polished states. */
public class Button extends JButton {

    public enum Variant { PRIMARY, SECONDARY, SOFT, GHOST, DANGER }

    private final Variant variant;
    private Icon.Glyph glyph;
    private int glyphSize = 17;
    private int radius = -1;
    private boolean compact;
    private boolean loading;

    public Button(String text) {
        this(text, Variant.PRIMARY, null);
    }

    public Button(String text, Variant variant) {
        this(text, variant, null);
    }

    public Button(String text, Variant variant, Icon.Glyph glyph) {
        super(text);
        this.variant = variant;
        this.glyph = glyph;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.BUTTON);
        setBorder(new EmptyBorder(10, 20, 10, 20));
        setForeground(foregroundFor(variant));

        // Focus ring for keyboard navigation
        setFocusable(true);
    }

    public Button compact(boolean compact) {
        this.compact = compact;
        int v = compact ? 8 : 10;
        int h = compact ? 16 : 20;
        setBorder(new EmptyBorder(v, h, v, h));
        setFont(compact ? Theme.SMALL_MEDIUM : Theme.BUTTON);
        revalidate();
        return this;
    }

    public Button radius(int radius) {
        this.radius = radius;
        repaint();
        return this;
    }

    public Button glyph(Icon.Glyph glyph) {
        this.glyph = glyph;
        revalidate();
        repaint();
        return this;
    }

    public Button loading(boolean loading) {
        this.loading = loading;
        setEnabled(!loading);
        repaint();
        return this;
    }

    private static Color foregroundFor(Variant variant) {
        return switch (variant) {
            case PRIMARY, DANGER -> Theme.TEXT_ON_ACCENT;
            case SECONDARY -> Theme.TEXT;
            case SOFT -> Theme.ACCENT;
            case GHOST -> Theme.TEXT_SECONDARY;
        };
    }

    @Override
    public Dimension getPreferredSize() {
        Insets in = getInsets();
        FontMetrics fm = getFontMetrics(getFont());
        int textWidth = getText() == null ? 0 : fm.stringWidth(getText());
        int iconWidth = (glyph == null || loading) ? 0 : glyphSize + (textWidth > 0 ? 8 : 0);
        int width = textWidth + iconWidth + in.left + in.right;
        int minH = compact ? 32 : 38;
        int height = Math.max(minH, fm.getHeight() + in.top + in.bottom);
        return new Dimension(width, height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Theme.quality(graphics);
        int w = getWidth();
        int h = getHeight();
        int r = radius >= 0 ? radius : h / 2;

        Color fill;
        Color text;
        Color border = null;
        int elevation = 0;
        boolean drawFocusRing = false;

        if (!isEnabled()) {
            fill = Theme.GRAY_200;
            text = Theme.TEXT_TERTIARY;
        } else {
            text = foregroundFor(variant);
            boolean hovered = getModel().isRollover();
            boolean pressed = getModel().isPressed() && getModel().isArmed();
            boolean focused = hasFocus();

            switch (variant) {
                case PRIMARY -> {
                    fill = Theme.ACCENT;
                    elevation = Theme.ELEVATION_1;
                    if (pressed) fill = Theme.ACCENT_PRESSED;
                    else if (hovered) fill = Theme.blend(Theme.ACCENT, Theme.TEXT, 0.06f);
                }
                case DANGER -> {
                    fill = Theme.RED;
                    elevation = Theme.ELEVATION_1;
                    if (pressed) fill = Theme.blend(Theme.RED, new Color(0x1D1D1F), 0.1f);
                    else if (hovered) fill = Theme.blend(Theme.RED, Theme.TEXT, 0.06f);
                }
                case SECONDARY -> {
                    fill = Theme.CARD;
                    border = hovered ? Theme.SEPARATOR_STRONG : Theme.SEPARATOR;
                    elevation = hovered ? Theme.ELEVATION_1 : Theme.ELEVATION_0;
                    if (pressed) fill = Theme.PRESSED;
                }
                case SOFT -> {
                    fill = Theme.ACCENT_SOFT;
                    elevation = Theme.ELEVATION_0;
                    if (pressed) fill = Theme.ACCENT_SOFT_HOVER;
                    else if (hovered) fill = Theme.ACCENT_SOFT_HOVER;
                }
                case GHOST -> {
                    fill = new Color(0, 0, 0, 0);
                    elevation = Theme.ELEVATION_0;
                    if (pressed) fill = Theme.HOVER;
                    else if (hovered) fill = Theme.HOVER;
                }
                default -> fill = Theme.ACCENT;
            }

            if (focused) {
                drawFocusRing = true;
            }
        }

        Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, r, r);

        // Shadow/elevation
        if (elevation > 0 && fill.getAlpha() > 0) {
            Theme.shadow(g, new RoundRectangle2D.Float(0, 1, w - 1, h - 2, r, r), elevation);
        }

        // Fill
        if (fill.getAlpha() > 0) {
            if (variant == Variant.PRIMARY && isEnabled()) {
                g.setPaint(new GradientPaint(0, 0, Theme.blend(fill, Color.WHITE, 0.1f), 0, h, fill));
            } else if (variant == Variant.DANGER && isEnabled()) {
                g.setPaint(new GradientPaint(0, 0, Theme.blend(fill, Color.WHITE, 0.08f), 0, h, fill));
            } else {
                g.setColor(fill);
            }
            g.fill(shape);
        }

        // Border
        if (border != null) {
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.draw(shape);
        }

        // Focus ring
        if (drawFocusRing) {
            g.setColor(Theme.alpha(Theme.ACCENT, 120));
            g.setStroke(new BasicStroke(2f));
            g.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3, h - 3, r, r));
        }

        // Loading spinner or content
        FontMetrics fm = g.getFontMetrics(getFont());
        String label = loading ? "" : (getText() == null ? "" : getText());
        int textWidth = fm.stringWidth(label);
        int iconW = (glyph == null || loading) ? 0 : glyphSize + (textWidth > 0 ? 8 : 0);
        int contentWidth = textWidth + iconW;
        int x = (w - contentWidth) / 2;
        int baseline = (h - fm.getHeight()) / 2 + fm.getAscent();

        if (loading) {
            // Simple spinner
            g.setColor(text);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = w / 2;
            int cy = h / 2;
            int sr = Math.min(w, h) / 5;
            long now = System.currentTimeMillis();
            float angle = (now % 1000) / 1000f * 360f;
            g.drawArc(cx - sr, cy - sr, sr * 2, sr * 2, (int) angle, 120);
        } else {
            if (glyph != null) {
                int iconY = (h - glyphSize) / 2;
                Icon.paint(g, glyph, x, iconY, glyphSize, text, false);
                x += glyphSize + (textWidth > 0 ? 8 : 0);
            }
            g.setFont(getFont());
            g.setColor(text);
            g.drawString(label, x, baseline);
        }
        g.dispose();
    }

    /** Simple hover helper for non-button surfaces. */
    public static void onHover(JComponent component, Runnable repaint) {
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                repaint.run();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                repaint.run();
            }
        });
    }
}
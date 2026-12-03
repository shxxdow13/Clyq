package com.clyq.gui.ui;

import javax.swing.*;
import java.awt.*;

/** A label that wraps to the available width and reports a matching height. */
public class WrapLabel extends JLabel {
    private String plain = "";
    private int lastWidth = -1;
    private int lineGap = 0;
    private int fixedWidth = -1;

    public WrapLabel(String text) {
        super();
        setOpaque(false);
        setVerticalAlignment(SwingConstants.TOP);
        setForeground(Theme.TEXT_SECONDARY);
        setFont(Theme.BODY);
        setPlainText(text);
    }

    public WrapLabel font(Font font) {
        setFont(font);
        lastWidth = -1;
        refresh();
        return this;
    }

    public WrapLabel color(Color color) {
        setForeground(color);
        return this;
    }

    public WrapLabel gap(int lineGap) {
        this.lineGap = lineGap;
        lastWidth = -1;
        refresh();
        return this;
    }

    public WrapLabel text(String text) {
        setPlainText(text);
        return this;
    }

    /** Wraps at a fixed pixel width, independent of the current bounds. */
    public WrapLabel fixedWidth(int width) {
        this.fixedWidth = width;
        lastWidth = -1;
        refresh();
        return this;
    }

    public String plainText() {
        return plain;
    }

    private void setPlainText(String text) {
        this.plain = text == null ? "" : text;
        lastWidth = -1;
        refresh();
    }

    private void refresh() {
        int width = fixedWidth > 0 ? fixedWidth : getWidth();
        if (width <= 0) {
            super.setText(plain);
            return;
        }
        if (width == lastWidth) {
            return;
        }
        lastWidth = width;
        String html = escape(plain).replace("\n", "<br>");
        String gapCss = lineGap > 0 ? "line-height:" + (lineGap + 150) + "%;" : "";
        String alignCss = getHorizontalAlignment() == SwingConstants.CENTER ? "text-align:center;" : "";
        super.setText("<html><div style='width:" + Math.max(20, width - 2) + "px;" + gapCss + alignCss + "'>"
                + html + "</div></html>");
        revalidate();
        if (getParent() != null) {
            getParent().revalidate();
        }
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        boolean changed = width != getWidth();
        super.setBounds(x, y, width, height);
        if (changed) {
            refresh();
        }
    }

    @Override
    public void setSize(int width, int height) {
        boolean changed = width != getWidth();
        super.setSize(width, height);
        if (changed) {
            refresh();
        }
    }

    @Override
    public Dimension getMinimumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(0, pref.height);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        // Before the first layout pass the label has no width, so Swing would
        // report the full unwrapped text width. Cap it so surrounding layouts
        // can shrink instead of forcing horizontal overflow.
        int cap = fixedWidth > 0 ? fixedWidth
                : (getWidth() > 0 ? getWidth()
                        : (getParent() != null && getParent().getWidth() > 0 ? getParent().getWidth() : 460));
        return new Dimension(Math.min(size.width, Math.max(60, cap)), size.height);
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

package com.clyq.gui.ui;

import javax.swing.*;
import java.awt.*;

/** Keeps a single child centered and capped to a comfortable reading width. */
public class Centering extends JPanel {
    private final int maxWidth;

    public Centering(int maxWidth) {
        this.maxWidth = maxWidth;
        setOpaque(false);
        setLayout(null);
    }

    public Centering(int maxWidth, Component child) {
        this(maxWidth);
        add(child);
    }

    public int getMaxWidth() {
        return maxWidth;
    }

    @Override
    public void doLayout() {
        if (getComponentCount() != 1) {
            super.doLayout();
            return;
        }
        int width = Math.min(getWidth(), maxWidth);
        int x = (getWidth() - width) / 2;
        getComponent(0).setBounds(x, 0, width, getHeight());
    }

    @Override
    public Dimension getPreferredSize() {
        if (getComponentCount() == 1) {
            Dimension child = getComponent(0).getPreferredSize();
            return new Dimension(Math.min(maxWidth, child.width), child.height);
        }
        return super.getPreferredSize();
    }
}

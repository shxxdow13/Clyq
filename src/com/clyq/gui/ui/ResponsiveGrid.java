package com.clyq.gui.ui;

import javax.swing.*;
import java.awt.*;

/** A lightweight responsive grid that reflows its children by available width. */
public class ResponsiveGrid extends JPanel {
    private int minColumnWidth;
    private int maxColumns;
    private int gap;

    public ResponsiveGrid(int minColumnWidth, int maxColumns, int gap) {
        this.minColumnWidth = minColumnWidth;
        this.maxColumns = maxColumns;
        this.gap = gap;
        setOpaque(false);
    }

    public ResponsiveGrid gap(int gap) {
        this.gap = gap;
        revalidate();
        return this;
    }

    public ResponsiveGrid minColumnWidth(int width) {
        this.minColumnWidth = width;
        revalidate();
        return this;
    }

    public ResponsiveGrid maxColumns(int columns) {
        this.maxColumns = columns;
        revalidate();
        return this;
    }

    private int columnsForWidth(int width) {
        if (width <= 0) {
            return maxColumns;
        }
        int columns = Math.max(1, (width + gap) / (minColumnWidth + gap));
        return Math.min(maxColumns, columns);
    }

    @Override
    public Dimension getPreferredSize() {
        int width = getWidth();
        if (width <= 0 && getParent() != null) {
            width = getParent().getWidth();
        }
        if (width <= 0) {
            width = minColumnWidth * maxColumns + gap * (maxColumns - 1);
        }
        int columns = columnsForWidth(width);
        int rows = Math.max(1, (int) Math.ceil(getComponentCount() / (double) columns));
        int cell = (width - gap * (columns - 1)) / Math.max(1, columns);
        int height = 0;
        for (int row = 0; row < rows; row++) {
            int rowHeight = 0;
            for (int col = 0; col < columns; col++) {
                int index = row * columns + col;
                if (index < getComponentCount()) {
                    rowHeight = Math.max(rowHeight, getComponent(index).getPreferredSize().height);
                }
            }
            height += rowHeight + (row > 0 ? gap : 0);
        }
        return new Dimension(width, Math.max(height, 0));
    }

    @Override
    public void doLayout() {
        int count = getComponentCount();
        if (count == 0) {
            return;
        }
        int columns = columnsForWidth(getWidth());
        int cellWidth = (getWidth() - gap * (columns - 1)) / Math.max(1, columns);
        int y = 0;
        for (int row = 0; row * columns < count; row++) {
            int rowHeight = 0;
            for (int col = 0; col < columns; col++) {
                int index = row * columns + col;
                if (index < count) {
                    rowHeight = Math.max(rowHeight, getComponent(index).getPreferredSize().height);
                }
            }
            for (int col = 0; col < columns; col++) {
                int index = row * columns + col;
                if (index < count) {
                    Component child = getComponent(index);
                    int x = col * (cellWidth + gap);
                    child.setBounds(x, y, cellWidth, Math.max(rowHeight, child.getPreferredSize().height));
                }
            }
            y += rowHeight + gap;
        }
    }

    @Override
    public void revalidate() {
        if (SwingUtilities.isEventDispatchThread() && getParent() != null) {
            getParent().revalidate();
        }
        super.revalidate();
    }
}

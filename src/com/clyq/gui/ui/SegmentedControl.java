package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** An iOS-style segmented control used for small, mutually exclusive choices. */
public class SegmentedControl extends JPanel {
    private final String[] options;
    private int selected;
    private final List<ChangeListener> listeners = new ArrayList<>();
    private int hover = -1;

    public SegmentedControl(String... options) {
        this.options = options;
        setOpaque(false);
        setFont(Theme.BODY_MEDIUM);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(Math.max(160, options.length * 94), 40));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int index = indexAt(e.getX());
                if (index >= 0 && index != selected) {
                    selected = index;
                    repaint();
                    ChangeEvent event = new ChangeEvent(SegmentedControl.this);
                    for (ChangeListener listener : listeners) {
                        listener.stateChanged(event);
                    }
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int index = indexAt(e.getX());
                if (index != hover) {
                    hover = index;
                    repaint();
                }
            }
        });
    }

    public SegmentedControl font(Font font) {
        setFont(font);
        repaint();
        return this;
    }

    public int getSelectedIndex() {
        return selected;
    }

    public String getSelectedValue() {
        return options[selected];
    }

    public SegmentedControl select(int index) {
        if (index >= 0 && index < options.length) {
            selected = index;
            repaint();
        }
        return this;
    }

    public void addChangeListener(ChangeListener listener) {
        listeners.add(listener);
    }

    private int indexAt(int x) {
        int width = Math.max(1, getWidth() - 8);
        int index = (x - 4) * options.length / width;
        return index < 0 || index >= options.length ? -1 : index;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, 40);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Theme.quality(graphics);
        int inset = 3;
        int width = getWidth() - inset * 2;
        int height = getHeight() - inset * 2;
        g.setColor(Theme.HOVER);
        g.fill(new RoundRectangle2D.Float(inset, inset, width, height, height, height));

        int selectedWidth = width / options.length;
        int selectedX = inset + selectedWidth * selected;
        Shape selectedShape = new RoundRectangle2D.Float(selectedX + 1, inset + 1,
                selectedWidth - 2, height - 2, height - 2, height - 2);
        Theme.shadow(g, selectedShape, Theme.ELEVATION_2);
        g.setColor(Theme.CARD);
        g.fill(selectedShape);

        FontMetrics fm = g.getFontMetrics(getFont());
        for (int i = 0; i < options.length; i++) {
            String label = options[i];
            int cellX = inset + selectedWidth * i;
            int textWidth = fm.stringWidth(label);
            int x = cellX + (selectedWidth - textWidth) / 2;
            int y = inset + (height - fm.getHeight()) / 2 + fm.getAscent();
            g.setFont(getFont());
            g.setColor(i == selected ? Theme.TEXT
                    : (i == hover ? Theme.TEXT_SECONDARY : Theme.TEXT_TERTIARY));
            g.drawString(label, x, y);
        }
        g.dispose();
    }
}

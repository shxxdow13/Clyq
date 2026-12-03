package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/** Standard screen scaffold: large title, supporting line, actions and a body. */
public class Page extends JPanel {
    private final JLabel titleLabel;
    private final WrapLabel subtitleLabel;
    private final JPanel actions;
    private final JPanel body;
    private int baseLeft = 34;
    private int baseRight = 34;
    private int baseTop = 30;

    public Page(String title, String subtitle) {
        super(new BorderLayout(0, 18));
        setOpaque(false);
        setBorder(new EmptyBorder(baseTop, baseLeft, 22, baseRight));

        titleLabel = UI.label(title, Theme.DISPLAY_2, Theme.TEXT);
        subtitleLabel = new WrapLabel(subtitle);
        subtitleLabel.font(Theme.BODY);
        subtitleLabel.color(Theme.TEXT_SECONDARY);

        JPanel copy = UI.vbox(5);
        copy.add(titleLabel);
        copy.add(subtitleLabel);

        actions = UI.hboxRight(10);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(copy, BorderLayout.CENTER);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        add(body, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean compact = getWidth() < Theme.MOBILE_BREAK;
                int lr = compact ? 18 : baseLeft;
                int top = compact ? 18 : baseTop;
                setBorder(new EmptyBorder(top, lr, compact ? 16 : 22, lr));
                titleLabel.setFont(compact ? Theme.TITLE : Theme.DISPLAY_2);
            }
        });
    }

    public JLabel titleLabel() {
        return titleLabel;
    }

    public JLabel subtitleLabel() {
        return subtitleLabel;
    }

    public Page title(String title) {
        titleLabel.setText(title);
        return this;
    }

    public Page subtitle(String subtitle) {
        subtitleLabel.text(subtitle);
        return this;
    }

    public Page actions(Component... components) {
        actions.removeAll();
        for (Component component : components) {
            if (component != null) {
                actions.add(component);
            }
        }
        actions.revalidate();
        actions.repaint();
        return this;
    }

    public JPanel actionsPanel() {
        return actions;
    }

    public Page body(Component component) {
        body.removeAll();
        if (component != null) {
            body.add(component, BorderLayout.CENTER);
        }
        body.revalidate();
        body.repaint();
        return this;
    }

    public JPanel bodyPanel() {
        return body;
    }

    public Page padding(int top, int left, int bottom, int right) {
        baseTop = top;
        baseLeft = left;
        baseRight = right;
        setBorder(new EmptyBorder(top, left, bottom, right));
        return this;
    }

    public static JPanel sectionHeader(String title, String actionText, Runnable action) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(UI.label(title, Theme.HEADLINE, Theme.TEXT), BorderLayout.WEST);
        if (action != null && actionText != null) {
            JButton button = new Button(actionText, Button.Variant.GHOST).compact(true);
            button.addActionListener(e -> action.run());
            row.add(button, BorderLayout.EAST);
        }
        return row;
    }
}

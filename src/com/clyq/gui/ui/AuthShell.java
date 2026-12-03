package com.clyq.gui.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Ellipse2D;

/** Responsive split layout used by sign in and sign up. */
public class AuthShell extends JPanel {
    private final JPanel visual;
    private final JPanel formHost;
    private final JPanel center;

    public AuthShell() {
        super(new BorderLayout());
        setBackground(Theme.BG_SOFT);

        visual = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = Theme.quality(graphics);
                g.setPaint(new GradientPaint(0, 0, new Color(0x0B1B3A), getWidth(), getHeight(),
                        new Color(0x004B99)));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(255, 255, 255, 16));
                g.fill(new Ellipse2D.Float(-getWidth() * 0.35f, -getHeight() * 0.25f,
                        getWidth() * 0.95f, getWidth() * 0.95f));
                g.setColor(new Color(80, 180, 255, 32));
                g.fill(new Ellipse2D.Float(getWidth() * 0.45f, getHeight() * 0.6f,
                        getWidth() * 0.85f, getWidth() * 0.85f));
                g.dispose();
            }
        };
        visual.setOpaque(false);
        visual.setPreferredSize(new Dimension(520, 0));
        buildVisual();
        add(visual, BorderLayout.WEST);

        formHost = new JPanel(new BorderLayout());
        formHost.setBackground(Theme.BG_SOFT);
        add(formHost, BorderLayout.CENTER);

        center = new ScrollablePanel();
        center.setOpaque(false);
        JScrollPane scroll = Scroll.of(center);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        formHost.add(scroll, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean compact = getWidth() < 940;
                visual.setVisible(!compact);
                formHost.setBorder(new EmptyBorder(compact ? 12 : 28, compact ? 0 : 28, 12, compact ? 0 : 28));
            }
        });
        SwingUtilities.invokeLater(() -> {
            boolean compact = getWidth() < 940;
            visual.setVisible(!compact);
            formHost.setBorder(new EmptyBorder(compact ? 12 : 28, compact ? 0 : 28, 12, compact ? 0 : 28));
        });
    }

    private void buildVisual() {
        JPanel content = UI.vbox(0);
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(0, 52, 0, 52));
        content.setMaximumSize(new Dimension(470, Integer.MAX_VALUE));

        Brand brand = new Brand(42, true).ink(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(brand);
        content.add(UI.gap(42));

        JLabel eyebrow = UI.label("WELCOME TO CLYQ", Theme.SMALL_MEDIUM, new Color(0x7EC4FF));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(eyebrow);
        content.add(UI.gap(12));

        JLabel headline = UI.label("<html>Your campus,<br>beautifully connected.</html>",
                Theme.font(Theme.DISPLAY_1, 44), Color.WHITE);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(headline);
        content.add(UI.gap(16));

        JLabel paragraph = new JLabel("<html>One calm place for your feed, clubs, events, messages and campus moments.</html>");
        paragraph.setFont(Theme.font(Theme.BODY, 16));
        paragraph.setForeground(new Color(210, 226, 245));
        paragraph.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(paragraph);
        content.add(UI.gap(38));

        content.add(feature(Icon.Glyph.SPARKLES, "A feed that feels like yours",
                "Follow the people and clubs you care about."));
        content.add(UI.gap(18));
        content.add(feature(Icon.Glyph.USERS, "Clubs, events and real campus life",
                "Join communities and never miss what's next."));
        content.add(UI.gap(18));
        content.add(feature(Icon.Glyph.RADIO, "Talk in the moment",
                "Jump into live walkie-talkie channels with your circle."));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        visual.add(content, gbc);
    }

    private JPanel feature(Icon.Glyph glyph, String title, String body) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        Surface tile = new Surface(new Color(255, 255, 255, 28), 13);
        tile.setPreferredSize(new Dimension(42, 42));
        tile.setLayout(new GridBagLayout());
        tile.add(new GlyphView(glyph, 19, new Color(0x9ED2FF)));
        row.add(tile, BorderLayout.WEST);
        JPanel copy = UI.vbox(2);
        copy.add(UI.label(title, Theme.BODY_MEDIUM, Color.WHITE));
        JLabel detail = UI.label(body, Theme.SMALL, new Color(185, 208, 236));
        copy.add(detail);
        row.add(copy, BorderLayout.CENTER);
        return row;
    }

    public AuthShell form(JComponent form) {
        center.removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.insets = new Insets(28, 18, 28, 18);
        gbc.anchor = GridBagConstraints.CENTER;
        center.add(form, gbc);
        center.revalidate();
        center.repaint();
        return this;
    }

    public static Surface card() {
        Surface card = new Surface(Theme.CARD, Theme.RADIUS_XL).shadow(true).border(Theme.SEPARATOR);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(30, 34, 30, 34));
        return card;
    }

    /** Grid-bag host that lets the auth form grow and scroll naturally. */
    private static final class ScrollablePanel extends JPanel implements Scrollable {
        private ScrollablePanel() {
            super(new GridBagLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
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
            return true;
        }
    }
}

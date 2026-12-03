package com.clyq.gui.screen;

import com.clyq.gui.MainFrame;

import com.clyq.core.DataManager;
import com.clyq.core.User;
import com.clyq.net.VoiceService;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The application shell. It adapts between a full desktop sidebar, a compact
 * tablet rail and a mobile tab bar without changing any screen code.
 */
public class DashboardPanel extends JPanel implements Refreshable {
    private static final Set<String> SECONDARY = Set.of("discover", "groups", "radio", "alerts");

    private final MainFrame mainFrame;
    private final CardLayout cards = new CardLayout();
    private final JPanel cardHost = new JPanel(cards);
    private final Map<String, JComponent> screens = new LinkedHashMap<>();
    private final Map<String, NavButton> sideNav = new LinkedHashMap<>();
    private final Map<String, TabButton> bottomNav = new LinkedHashMap<>();
    private final Map<String, String[]> navMeta = new LinkedHashMap<>();

    private final JPanel rootBody;
    private final JPanel sidebar;
    private final JPanel bottomBar;
    private final JPanel mobileHeader;
    private final Brand sidebarBrand;
    private final Button composeButton;
    private final JLabel sectionLabel;
    private final JLabel footerName;
    private final JLabel footerRole;
    private final JPanel footerText;
    private final Avatar footerAvatar;
    private final Avatar mobileAvatar;
    private final IconButton mobileBell;
    private final JLabel mobileBellBadge;
    private final TabButton moreTab;

    private String current = "feed";
    private int layoutMode = -1;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        cardHost.setOpaque(false);

        Centering centered = new Centering(1160);
        centered.add(cardHost);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.BG);
        content.add(centered, BorderLayout.CENTER);

        rootBody = new JPanel(new BorderLayout());
        rootBody.setBackground(Theme.BG);
        rootBody.add(content, BorderLayout.CENTER);

        // ----- Sidebar (desktop + tablet rail) -----
        sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.CARD);
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, Theme.SEPARATOR));
        sidebar.setPreferredSize(new Dimension(Theme.SIDEBAR_W, 0));

        JPanel sidebarTop = UI.vbox(0);
        sidebarTop.setBorder(new EmptyBorder(22, 16, 10, 16));
        sidebarBrand = new Brand(34, true);
        sidebarBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarTop.add(sidebarBrand);
        sidebarTop.add(UI.gap(18));

        composeButton = new Button("New post", Button.Variant.PRIMARY, Icon.Glyph.PLUS);
        composeButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        composeButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        composeButton.addActionListener(e -> {
            navigate("feed");
            if (screens.get("feed") instanceof FeedPanel feed) {
                feed.focusComposer();
            }
        });
        sidebarTop.add(composeButton);
        sidebarTop.add(UI.gap(20));

        sectionLabel = UI.label("YOUR CAMPUS", Theme.FOOTNOTE, Theme.TEXT_TERTIARY);
        sectionLabel.setBorder(new EmptyBorder(0, 10, 8, 0));
        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarTop.add(sectionLabel);
        sidebar.add(sidebarTop, BorderLayout.NORTH);

        JPanel navList = UI.vbox(2);
        navList.setBorder(new EmptyBorder(0, 10, 10, 10));
        addNav(navList, "feed", "Home", "Your campus feed", Icon.Glyph.HOME);
        addNav(navList, "explore", "Explore", "Find people and interests", Icon.Glyph.SEARCH);
        addNav(navList, "discover", "Discover", "Trends and activity", Icon.Glyph.SPARKLES);
        addNav(navList, "groups", "Groups", "Clubs and communities", Icon.Glyph.USERS);
        addNav(navList, "events", "Events", "What's happening", Icon.Glyph.CALENDAR);
        addNav(navList, "chat", "Messages", "Campus conversation", Icon.Glyph.CHAT);
        addNav(navList, "radio", "Walkie", "Live voice channels", Icon.Glyph.RADIO);
        addNav(navList, "alerts", "Alerts", "Notifications", Icon.Glyph.BELL);
        addNav(navList, "profile", "Profile", "You and your posts", Icon.Glyph.PERSON);

        JScrollPane navScroll = Scroll.of(navList);
        navScroll.setOpaque(false);
        navScroll.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        sidebar.add(navScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, Theme.SEPARATOR));
        footerAvatar = new Avatar("Clyq", 36);
        footerAvatar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        footerAvatar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navigate("profile");
            }
        });
        footer.add(footerAvatar);
        footerText = UI.vbox(1);
        footerName = UI.label("Campus member", Theme.SMALL_MEDIUM, Theme.TEXT);
        footerRole = UI.label("Student", Theme.FOOTNOTE, Theme.TEXT_TERTIARY);
        footerText.add(footerName);
        footerText.add(footerRole);
        footer.add(footerText);
        Button logout = new Button("", Button.Variant.GHOST, Icon.Glyph.LOGOUT).compact(true);
        logout.setToolTipText("Sign out");
        logout.setBorder(new EmptyBorder(6, 8, 6, 8));
        logout.addActionListener(e -> logout());
        footer.add(logout);
        sidebar.add(footer, BorderLayout.SOUTH);

        rootBody.add(sidebar, BorderLayout.WEST);

        // ----- Mobile top bar -----
        mobileHeader = new JPanel(new BorderLayout(12, 0));
        mobileHeader.setBackground(Theme.CARD);
        mobileHeader.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.SEPARATOR),
                new EmptyBorder(9, 16, 9, 12)));
        mobileHeader.add(new Brand(28, true), BorderLayout.WEST);

        JPanel mobileActions = UI.hboxRight(10);
        mobileBellBadge = UI.label("", Theme.FOOTNOTE, Theme.CARD);
        mobileBell = new IconButton(Icon.Glyph.BELL);
        mobileBell.addActionListener(e -> navigate("alerts"));
        mobileBell.setBadgeLabel(mobileBellBadge);
        mobileActions.add(mobileBell);

        mobileAvatar = new Avatar("Clyq", 32);
        mobileAvatar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        mobileAvatar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navigate("profile");
            }
        });
        mobileActions.add(mobileAvatar);
        mobileHeader.add(mobileActions, BorderLayout.EAST);

        // ----- Mobile tab bar -----
        bottomBar = new JPanel(new GridLayout(1, 6, 0, 0));
        bottomBar.setBackground(Theme.CARD);
        bottomBar.setBorder(new MatteBorder(1, 0, 0, 0, Theme.SEPARATOR));
        bottomBar.setPreferredSize(new Dimension(0, 64));
        addBottomTab("feed", "Home", Icon.Glyph.HOME);
        addBottomTab("explore", "Explore", Icon.Glyph.SEARCH);
        addBottomTab("events", "Events", Icon.Glyph.CALENDAR);
        addBottomTab("chat", "Chat", Icon.Glyph.CHAT);
        addBottomTab("profile", "Profile", Icon.Glyph.PERSON);
        moreTab = new TabButton("more", "More", Icon.Glyph.MORE);
        moreTab.addActionListener(e -> showMoreSheet());
        bottomBar.add(moreTab);

        // ----- Assemble -----
        add(mobileHeader, BorderLayout.NORTH);
        add(rootBody, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);

        buildScreens();
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                updateLayoutMode();
            }
        });
        SwingUtilities.invokeLater(() -> {
            updateLayoutMode();
            navigate("feed");
            refresh();
        });

        // Live sync: whenever the hub pushes new data, refresh the visible
        // screen and the unread badges immediately.
        DataManager.getInstance().addListener(category -> SwingUtilities.invokeLater(() -> {
            updateBadges();
            refreshCurrent();
        }));
    }

    private void buildScreens() {
        addScreen("feed", new FeedPanel());
        addScreen("explore", new ExplorePanel());
        addScreen("discover", new DiscoverHomePanel());
        addScreen("groups", new GroupsPanel());
        addScreen("events", new EventsPanel());
        addScreen("chat", new ChatPanel());
        addScreen("radio", new WalkieTalkiePanel());
        addScreen("alerts", new NotificationsPanel());
        addScreen("profile", new ProfilePanel());
    }

    private void addScreen(String key, JComponent screen) {
        screens.put(key, screen);
        cardHost.add(screen, key);
    }

    private void addNav(JPanel container, String key, String label, String subtitle, Icon.Glyph glyph) {
        navMeta.put(key, new String[] { label, subtitle });
        NavButton button = new NavButton(label, glyph);
        button.addActionListener(e -> navigate(key));
        sideNav.put(key, button);
        container.add(button);
        container.add(UI.gap(2));
    }

    private void addBottomTab(String key, String label, Icon.Glyph glyph) {
        TabButton tab = new TabButton(key, label, glyph);
        tab.addActionListener(e -> navigate(key));
        bottomNav.put(key, tab);
        bottomBar.add(tab);
    }

    public void navigate(String key) {
        if (!screens.containsKey(key)) {
            return;
        }
        current = key;
        cards.show(cardHost, key);
        for (Map.Entry<String, NavButton> entry : sideNav.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(key));
        }
        for (Map.Entry<String, TabButton> entry : bottomNav.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(key));
        }
        moreTab.setActive(SECONDARY.contains(key));
        JComponent screen = screens.get(key);
        if (screen instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
    }

    @Override
    public void refresh() {
        User user = DataManager.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        String name = user.getName();
        footerName.setText(name);
        footerRole.setText(prettify(user.getUserType()));
        footerAvatar.seed(name);
        mobileAvatar.seed(name);

        updateBadges();

        for (JComponent screen : screens.values()) {
            if (screen instanceof Refreshable refreshable) {
                refreshable.refresh();
            }
        }
        revalidate();
        repaint();
    }

    /** Refreshes the unread counters in the sidebar and the mobile top bar. */
    private void updateBadges() {
        User user = DataManager.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        int unread = DataManager.getInstance().getUnreadNotificationCount(user.getId());
        sideNav.get("alerts").setBadge(unread);
        mobileBell.setBadge(unread);
        mobileBellBadge.setText(unread > 99 ? "99+" : String.valueOf(unread));
        mobileBellBadge.setVisible(unread > 0);
        mobileBellBadge.setBorder(new EmptyBorder(1, 4, 1, 4));
        mobileBellBadge.setOpaque(true);
        mobileBellBadge.setBackground(Theme.RED);
        mobileBellBadge.setForeground(Theme.CARD);
        mobileBellBadge.setHorizontalAlignment(SwingConstants.CENTER);
    }

    public void refreshCurrent() {
        JComponent screen = screens.get(current);
        if (screen instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
    }

    private static String prettify(String value) {
        if (value == null || value.isBlank()) {
            return "Member";
        }
        String lower = value.substring(1).toLowerCase();
        return value.charAt(0) + lower;
    }

    private void logout() {
        VoiceService.get().shutdown();
        DataManager.getInstance().setCurrentUser(null);
        mainFrame.showLogin();
    }

    private void updateLayoutMode() {
        int width = getWidth();
        int mode = width < Theme.MOBILE_BREAK ? 0 : (width < Theme.TABLET_BREAK ? 1 : 2);
        if (mode == layoutMode) {
            return;
        }
        layoutMode = mode;
        boolean mobile = mode == 0;
        boolean rail = mode == 1;

        sidebar.setVisible(!mobile);
        mobileHeader.setVisible(mobile);
        bottomBar.setVisible(mobile);
        sidebar.setPreferredSize(new Dimension(rail ? Theme.RAIL_W : Theme.SIDEBAR_W, 0));

        sidebarBrand.compact(rail);
        composeButton.setText(rail ? "" : "New post");
        composeButton.setToolTipText(rail ? "New post" : null);
        composeButton.setBorder(new EmptyBorder(10, rail ? 12 : 20, 10, rail ? 12 : 20));
        sectionLabel.setVisible(!rail);
        footerText.setVisible(!rail);
        footerAvatar.setMinimumSize(new Dimension(rail ? 32 : 36, rail ? 32 : 36));

        for (NavButton button : sideNav.values()) {
            button.compact(rail);
        }
        rootBody.revalidate();
        revalidate();
        repaint();
    }

    private void showMoreSheet() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog sheet = new JDialog(owner, "More", JDialog.ModalityType.APPLICATION_MODAL);
        sheet.setUndecorated(true);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.CARD);
        content.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 1, 1, 1, Theme.SEPARATOR),
                new EmptyBorder(18, 18, 18, 18)));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UI.label("More", Theme.TITLE, Theme.TEXT), BorderLayout.WEST);
        Button close = new Button("", Button.Variant.GHOST, Icon.Glyph.CLOSE).compact(true);
        close.setBorder(new EmptyBorder(6, 8, 6, 8));
        close.addActionListener(e -> sheet.dispose());
        header.add(close, BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);

        JPanel rows = UI.vbox(6);
        for (String key : new String[] { "discover", "groups", "radio", "alerts" }) {
            String[] meta = navMeta.get(key);
            Icon.Glyph glyph = switch (key) {
                case "discover" -> Icon.Glyph.SPARKLES;
                case "groups" -> Icon.Glyph.USERS;
                case "radio" -> Icon.Glyph.RADIO;
                default -> Icon.Glyph.BELL;
            };
            rows.add(new MenuRow(meta[0], meta[1], glyph, () -> {
                sheet.dispose();
                navigate(key);
            }));
            rows.add(UI.gap(2));
        }
        content.add(rows, BorderLayout.CENTER);

        Button signOut = new Button("Sign out", Button.Variant.SECONDARY, Icon.Glyph.LOGOUT);
        signOut.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signOut.addActionListener(e -> {
            sheet.dispose();
            logout();
        });
        content.add(signOut, BorderLayout.SOUTH);

        int width = Math.min(430, owner != null ? owner.getWidth() - 28 : 380);
        int height = 392;
        sheet.setContentPane(content);
        sheet.setSize(width, height);
        if (owner != null) {
            sheet.setLocation(owner.getX() + (owner.getWidth() - width) / 2,
                    owner.getY() + owner.getHeight() - height);
        } else {
            sheet.setLocationRelativeTo(this);
        }
        sheet.setVisible(true);
    }

    // ------------------------------------------------------------------
    // Navigation pieces
    // ------------------------------------------------------------------

    private static final class NavButton extends JComponent {
        private final String text;
        private final Icon.Glyph glyph;
        private boolean active;
        private boolean hover;
        private boolean compact;
        private int badge;

        private NavButton(String text, Icon.Glyph glyph) {
            this.text = text;
            this.glyph = glyph;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(text);
            setPreferredSize(new Dimension(220, 42));
            setMinimumSize(new Dimension(44, 42));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    for (java.awt.event.ActionListener listener : getListeners(java.awt.event.ActionListener.class)) {
                        listener.actionPerformed(new java.awt.event.ActionEvent(NavButton.this, 0, text));
                    }
                }
            });
        }

        public void addActionListener(java.awt.event.ActionListener listener) {
            listenerList.add(java.awt.event.ActionListener.class, listener);
        }

        private void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        private void setBadge(int badge) {
            this.badge = badge;
            repaint();
        }

        private void compact(boolean compact) {
            this.compact = compact;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Theme.quality(graphics);
            int x = compact ? (getWidth() - 44) / 2 : 0;
            int w = compact ? 44 : getWidth();
            Shape pill = new java.awt.geom.RoundRectangle2D.Float(x, 1, w - 1, getHeight() - 2, 12, 12);
            if (active) {
                g.setColor(Theme.ACCENT_SOFT);
                g.fill(pill);
            } else if (hover) {
                g.setColor(Theme.HOVER);
                g.fill(pill);
            }

            Color ink = active ? Theme.ACCENT : (hover ? Theme.TEXT : Theme.TEXT_SECONDARY);
            int iconSize = 20;
            int iconX = compact ? (getWidth() - iconSize) / 2 : 14;
            Icon.paint(g, glyph, iconX, (getHeight() - iconSize) / 2, iconSize, ink, false);

            if (!compact) {
                g.setFont(active ? Theme.NAV : Theme.BODY_MEDIUM);
                g.setColor(ink);
                FontMetrics fm = g.getFontMetrics();
                int baseline = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g.drawString(text, 46, baseline);
            }

            if (badge > 0) {
                String value = badge > 9 ? "9+" : String.valueOf(badge);
                g.setFont(Theme.FOOTNOTE);
                FontMetrics fm = g.getFontMetrics();
                int bw = Math.max(18, fm.stringWidth(value) + 9);
                int bx = compact ? (getWidth() + 18) / 2 : getWidth() - bw - 10;
                int by = compact ? 7 : (getHeight() - 18) / 2;
                g.setColor(Theme.RED);
                g.fillRoundRect(bx, by, bw, 18, 18, 18);
                g.setColor(Theme.CARD);
                int tx = bx + (bw - fm.stringWidth(value)) / 2;
                int ty = by + (18 - fm.getHeight()) / 2 + fm.getAscent();
                g.drawString(value, tx, ty);
            }
            g.dispose();
        }
    }

    private static final class TabButton extends JComponent {
        private final String key;
        private final String text;
        private final Icon.Glyph glyph;
        private boolean active;
        private int badge;

        private TabButton(String key, String text, Icon.Glyph glyph) {
            this.key = key;
            this.text = text;
            this.glyph = glyph;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    for (java.awt.event.ActionListener listener : getListeners(java.awt.event.ActionListener.class)) {
                        listener.actionPerformed(new java.awt.event.ActionEvent(TabButton.this, 0, key));
                    }
                }
            });
        }

        public void addActionListener(java.awt.event.ActionListener listener) {
            listenerList.add(java.awt.event.ActionListener.class, listener);
        }

        private void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        private void setBadge(int badge) {
            this.badge = badge;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Theme.quality(graphics);
            Color ink = active ? Theme.ACCENT : Theme.TEXT_TERTIARY;
            int iconSize = 21;
            Icon.paint(g, glyph, (getWidth() - iconSize) / 2, 9, iconSize, ink, false);
            g.setFont(active ? Theme.FOOTNOTE.deriveFont(Font.BOLD) : Theme.FOOTNOTE);
            g.setColor(ink);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, getHeight() - 10);
            if (badge > 0) {
                int x = (getWidth() + iconSize) / 2 + 1;
                g.setColor(Theme.RED);
                g.fillOval(x, 7, 8, 8);
            }
            g.dispose();
        }
    }

    private static final class IconButton extends JComponent {
        private final Icon.Glyph glyph;
        private boolean hover;
        private int badge;
        private JLabel badgeLabel;

        private IconButton(Icon.Glyph glyph) {
            this.glyph = glyph;
            setPreferredSize(new Dimension(38, 38));
            setMinimumSize(new Dimension(38, 38));
            setMaximumSize(new Dimension(38, 38));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    for (java.awt.event.ActionListener listener : getListeners(java.awt.event.ActionListener.class)) {
                        listener.actionPerformed(new java.awt.event.ActionEvent(IconButton.this, 0, "click"));
                    }
                }
            });
        }

        public void addActionListener(java.awt.event.ActionListener listener) {
            listenerList.add(java.awt.event.ActionListener.class, listener);
        }

        private void setBadge(int badge) {
            this.badge = badge;
            repaint();
        }

        private void setBadgeLabel(JLabel label) {
            this.badgeLabel = label;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Theme.quality(graphics);
            if (hover) {
                g.setColor(Theme.HOVER);
                g.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
            }
            int size = 20;
            Icon.paint(g, glyph, (getWidth() - size) / 2, (getHeight() - size) / 2, size,
                    hover ? Theme.TEXT : Theme.TEXT_SECONDARY, false);
            if (badge > 0) {
                g.setColor(Theme.RED);
                g.fillOval(getWidth() - 13, 5, 8, 8);
            }
            g.dispose();
        }
    }

    private final class MenuRow extends JPanel {
        private boolean hover;

        private MenuRow(String title, String subtitle, Icon.Glyph glyph, Runnable action) {
            super(new BorderLayout(12, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(9, 10, 9, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            add(UI.iconTile(glyph, Theme.ACCENT_SOFT, Theme.ACCENT, 38), BorderLayout.WEST);
            JPanel copy = UI.vbox(2);
            copy.add(UI.label(title, Theme.BODY_MEDIUM, Theme.TEXT));
            copy.add(UI.label(subtitle, Theme.SMALL, Theme.TEXT_SECONDARY));
            add(copy, BorderLayout.CENTER);
            add(new GlyphView(Icon.Glyph.CHEVRON_RIGHT, 16, Theme.TEXT_TERTIARY), BorderLayout.EAST);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (hover) {
                Graphics2D g = Theme.quality(graphics);
                g.setColor(Theme.HOVER);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g.dispose();
            }
            super.paintComponent(graphics);
        }
    }
}


package com.clyq.gui.screen;

import com.clyq.ai.TrendingAnalyzer;
import com.clyq.core.DataManager;
import com.clyq.core.Post;
import com.clyq.core.User;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** A calm snapshot of campus activity, trends and people. */
public class DiscoverHomePanel extends Page implements Refreshable {
    private final ResponsiveGrid stats;
    private final ResponsiveGrid columns;
    private final JPanel trendingList;
    private final JPanel activeList;

    public DiscoverHomePanel() {
        super("Discover", "What's moving across campus right now.");

        JPanel content = UI.vbox(0);
        content.setBorder(new EmptyBorder(2, 0, 12, 0));

        stats = new ResponsiveGrid(160, 4, 12);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(stats);
        content.add(UI.gap(18));

        columns = new ResponsiveGrid(330, 2, 14);
        columns.setAlignmentX(Component.LEFT_ALIGNMENT);

        Surface trends = card("Trending now", "Hashtags gaining momentum", Icon.Glyph.SPARKLES,
                Theme.PURPLE_SOFT, Theme.PURPLE);
        trendingList = UI.vbox(0);
        trends.add(trendingList, BorderLayout.CENTER);
        columns.add(trends);

        Surface people = card("Most active", "People shaping the conversation", Icon.Glyph.USERS,
                Theme.ACCENT_SOFT, Theme.ACCENT);
        activeList = UI.vbox(0);
        people.add(activeList, BorderLayout.CENTER);
        columns.add(people);

        content.add(columns);
        body(Scroll.of(content));
        refresh();
    }

    private Surface card(String title, String subtitle, Icon.Glyph glyph, Color tint, Color ink) {
        Surface card = UI.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 18, 16, 18));
        card.setMinimumSize(new Dimension(0, 240));

        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        head.add(UI.iconTile(glyph, tint, ink, 40), BorderLayout.WEST);
        JPanel copy = UI.vbox(2);
        copy.add(UI.label(title, Theme.HEADLINE, Theme.TEXT));
        copy.add(UI.label(subtitle, Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        head.add(copy, BorderLayout.CENTER);
        card.add(head, BorderLayout.NORTH);
        return card;
    }

    @Override
    public void refresh() {
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }

        stats.removeAll();
        stats.add(UI.stat(String.valueOf(me.getFollowerCount()), "Followers", Icon.Glyph.USERS,
                Theme.ACCENT_SOFT, Theme.ACCENT));
        stats.add(UI.stat(String.valueOf(DataManager.getInstance().getPostsByUser(me.getId()).size()), "Your posts",
                Icon.Glyph.EDIT, Theme.PURPLE_SOFT, Theme.PURPLE));
        stats.add(UI.stat(String.valueOf(DataManager.getInstance().getUnreadNotificationCount(me.getId())),
                "Unread alerts", Icon.Glyph.BELL, Theme.ORANGE_SOFT, Theme.ORANGE));
        stats.add(UI.stat(String.valueOf(me.getFollowingCount()), "Following", Icon.Glyph.SPARKLES,
                Theme.GREEN_SOFT, Theme.GREEN));
        stats.revalidate();
        stats.repaint();

        List<Post> posts = DataManager.getInstance().getAllPosts();
        List<String> trending = TrendingAnalyzer.getTrendingHashtags(posts, 6);
        trendingList.removeAll();
        if (trending.isEmpty()) {
            trendingList.add(empty(Icon.Glyph.SPARKLES, "No trends yet",
                    "Start one by posting with a hashtag."));
        } else {
            int rank = 1;
            for (String tag : trending) {
                trendingList.add(trendRow(rank++, tag, posts));
                trendingList.add(UI.gap(8));
            }
        }
        trendingList.revalidate();
        trendingList.repaint();

        List<User> active = TrendingAnalyzer.getActiveUsers(DataManager.getInstance().getUsers(), posts, 6);
        activeList.removeAll();
        if (active.isEmpty()) {
            activeList.add(empty(Icon.Glyph.USERS, "No activity yet",
                    "Campus will show up here as people post."));
        } else {
            int rank = 1;
            for (User user : active) {
                activeList.add(activeRow(rank++, user));
                activeList.add(UI.gap(8));
            }
        }
        activeList.revalidate();
        activeList.repaint();
    }

    private JComponent trendRow(int rank, String tag, List<Post> posts) {
        Surface row = new Surface(Theme.BG_SOFT, Theme.RADIUS_M);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(10, 12, 10, 12));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        row.add(rankBadge(rank), BorderLayout.WEST);

        long mentions = posts.stream().filter(p -> p.getContent() != null
                && p.getContent().toLowerCase().contains("#" + tag.toLowerCase())).count();
        JPanel copy = UI.vbox(2);
        copy.add(UI.label("#" + tag, Theme.BODY_MEDIUM, Theme.TEXT));
        copy.add(UI.label(mentions + (mentions == 1 ? " post" : " posts") + " on campus", Theme.FOOTNOTE,
                Theme.TEXT_TERTIARY));
        row.add(copy, BorderLayout.CENTER);
        row.add(new GlyphView(Icon.Glyph.SPARKLES, 16, Theme.TEXT_TERTIARY), BorderLayout.EAST);
        return row;
    }

    private JComponent activeRow(int rank, User user) {
        Surface row = new Surface(Theme.BG_SOFT, Theme.RADIUS_M);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(10, 12, 10, 12));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        row.add(rankBadge(rank), BorderLayout.WEST);

        JPanel person = new JPanel(new BorderLayout(10, 0));
        person.setOpaque(false);
        person.add(new Avatar(user.getName(), 34), BorderLayout.WEST);
        JPanel copy = UI.vbox(2);
        copy.add(UI.label(user.getName(), Theme.BODY_MEDIUM, Theme.TEXT));
        copy.add(UI.label(prettify(user.getUserType()), Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        person.add(copy, BorderLayout.CENTER);
        row.add(person, BorderLayout.CENTER);
        return row;
    }

    private JComponent rankBadge(int rank) {
        Surface badge = new Surface(Theme.CARD, Theme.RADIUS_S);
        badge.setLayout(new GridBagLayout());
        badge.setPreferredSize(new Dimension(28, 28));
        badge.add(UI.label(String.valueOf(rank), Theme.SMALL_MEDIUM, Theme.TEXT_SECONDARY));
        return badge;
    }

    private JComponent empty(Icon.Glyph glyph, String title, String body) {
        JPanel panel = UI.emptyState(glyph, title, body);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private static String prettify(String value) {
        if (value == null || value.isBlank()) {
            return "Member";
        }
        return value.charAt(0) + value.substring(1).toLowerCase();
    }
}


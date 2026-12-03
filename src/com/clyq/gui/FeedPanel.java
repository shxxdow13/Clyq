package com.clyq.gui;

import com.clyq.ai.ContentModerator;
import com.clyq.ai.RecommendationEngine;
import com.clyq.ai.TrendingAnalyzer;
import com.clyq.core.*;
import com.clyq.core.Event;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

public class FeedPanel extends Page implements Refreshable {
    private static final int MAX_POST_LENGTH = 500;

    private final Consumer<String> navigator;
    private final JPanel postsList;
    private final JPanel rail;
    private final JPanel railHolder;
    private final JScrollPane feedScroll;
    private final ComposerArea composer;
    private final JLabel characterCount;
    private final JLabel composerStatus;

    public FeedPanel() {
        this(null);
    }

    public FeedPanel(Consumer<String> navigator) {
        super("Home", "Your campus, in one place.");
        this.navigator = navigator;

        postsList = UI.vbox(0);
        postsList.setBorder(new EmptyBorder(0, 0, 12, 0));
        feedScroll = Scroll.of(postsList);

        JPanel split = new JPanel(new BorderLayout(22, 0));
        split.setOpaque(false);
        split.add(feedScroll, BorderLayout.CENTER);

        rail = UI.vbox(0);
        railHolder = new JPanel(new BorderLayout());
        railHolder.setOpaque(false);
        railHolder.setPreferredSize(new Dimension(286, 0));
        railHolder.add(rail, BorderLayout.NORTH);
        split.add(railHolder, BorderLayout.EAST);
        body(split);

        composer = new ComposerArea("Share something with your campus...");
        composer.setFont(Theme.BODY);
        composer.setForeground(Theme.TEXT);
        composer.setCaretColor(Theme.ACCENT);
        composer.setLineWrap(true);
        composer.setWrapStyleWord(true);
        composer.setRows(2);
        composer.setOpaque(false);
        composer.setBorder(new EmptyBorder(10, 12, 10, 12));

        characterCount = UI.label("0 / " + MAX_POST_LENGTH, Theme.FOOTNOTE, Theme.TEXT_TERTIARY);
        composerStatus = UI.label(" ", Theme.FOOTNOTE, Theme.GREEN);
        UI.onDocumentChange(composer, this::updateCharacterCount);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                railHolder.setVisible(getWidth() >= 860);
            }
        });
        SwingUtilities.invokeLater(() -> railHolder.setVisible(getWidth() >= 860));

        refresh();
    }

    private JComponent buildComposer() {
        User user = DataManager.getInstance().getCurrentUser();
        Surface card = UI.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 18, 16, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.add(new Avatar(user == null ? "Clyq" : user.getName(), 40), BorderLayout.WEST);
        JPanel copy = UI.vbox(2);
        copy.add(UI.label("What's on your mind?", Theme.BODY_MEDIUM, Theme.TEXT));
        copy.add(UI.label("Posting to the campus feed", Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        header.add(copy, BorderLayout.CENTER);
        card.add(header, BorderLayout.NORTH);

        Surface input = new Surface(Theme.BG_SOFT, Theme.RADIUS_M).border(Theme.SEPARATOR);
        input.setLayout(new BorderLayout());
        input.add(composer, BorderLayout.CENTER);
        card.add(input, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);
        JPanel meta = UI.hbox(12);
        meta.add(characterCount);
        meta.add(composerStatus);
        footer.add(meta, BorderLayout.WEST);
        Button post = new Button("Post", Button.Variant.PRIMARY, Icon.Glyph.SEND).compact(true);
        post.addActionListener(e -> createPost());
        footer.add(post, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void updateCharacterCount() {
        int length = composer.getText().length();
        characterCount.setText(length + " / " + MAX_POST_LENGTH);
        characterCount.setForeground(length > MAX_POST_LENGTH ? Theme.RED : Theme.TEXT_TERTIARY);
    }

    private void createPost() {
        String content = composer.getText().trim();
        if (content.isEmpty()) {
            composerStatus.setForeground(Theme.RED);
            composerStatus.setText("Write something first.");
            return;
        }
        if (content.length() > MAX_POST_LENGTH) {
            composerStatus.setForeground(Theme.RED);
            composerStatus.setText("Posts are limited to " + MAX_POST_LENGTH + " characters.");
            return;
        }
        String moderation = ContentModerator.checkContent(content);
        if (moderation != null) {
            composerStatus.setForeground(Theme.RED);
            composerStatus.setText(moderation);
            return;
        }
        User currentUser = DataManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            return;
        }
        Post post = new Post("P" + System.currentTimeMillis(), currentUser.getId(), content);
        DataManager.getInstance().addPost(post);
        composer.setText("");
        composerStatus.setForeground(Theme.GREEN);
        composerStatus.setText("Posted just now.");
        Timer clear = new Timer(2600, e -> composerStatus.setText(" "));
        clear.setRepeats(false);
        clear.start();
        refresh();
        composer.requestFocusInWindow();
    }

    public void focusComposer() {
        SwingUtilities.invokeLater(() -> {
            composer.requestFocusInWindow();
            feedScroll.getVerticalScrollBar().setValue(0);
        });
    }

    @Override
    public void refresh() {
        User user = DataManager.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        String greeting = switch (LocalTime.now().getHour()) {
            case 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11 -> "Good morning";
            case 12, 13, 14, 15, 16, 17 -> "Good afternoon";
            default -> "Good evening";
        };
        subtitle(greeting + ", " + UI.firstName(user.getName()) + ". Here's what's happening on campus.");

        postsList.removeAll();
        postsList.add(buildComposer());
        postsList.add(UI.gap(14));

        List<Post> feedPosts = DataManager.getInstance().getFeedPosts(user.getId());
        if (feedPosts.isEmpty()) {
            postsList.add(UI.emptyState(Icon.Glyph.COMMENT, "Your feed is quiet",
                    "Follow a few people or share the first post."));
        } else {
            for (Post post : feedPosts) {
                JComponent card = createPostCard(post);
                postsList.add(card);
                postsList.add(UI.gap(12));
            }
        }
        postsList.revalidate();
        postsList.repaint();
        rebuildRail();
    }

    private JComponent createPostCard(Post post) {
        User currentUser = DataManager.getInstance().getCurrentUser();
        User author = DataManager.getInstance().getUserById(post.getAuthorId());
        String authorName = author == null ? "Campus member" : author.getName();
        boolean mine = currentUser != null && post.getAuthorId().equals(currentUser.getId());

        Surface card = UI.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(17, 18, 14, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.add(new Avatar(authorName, 42, true), BorderLayout.WEST);

        JPanel copy = UI.vbox(2);
        copy.add(UI.label(authorName, Theme.BODY_MEDIUM, Theme.TEXT));
        String role = author == null ? "Campus" : prettify(author.getUserType());
        copy.add(UI.label(role + " Â· " + Theme.timeAgo(post.getTimestamp()), Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        header.add(copy, BorderLayout.CENTER);

        JPanel right = UI.hboxRight(6);
        right.add(new Pill("Public", Theme.TEXT_TERTIARY, Theme.BG_SOFT).outline(true));
        if (mine) {
            Button delete = new Button("", Button.Variant.GHOST, Icon.Glyph.TRASH).compact(true);
            delete.setBorder(new EmptyBorder(5, 7, 5, 7));
            delete.setToolTipText("Delete post");
            delete.addActionListener(e -> deletePost(post));
            right.add(delete);
        }
        header.add(right, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JPanel body = UI.vbox(10);
        WrapLabel content = new WrapLabel(post.getContent());
        content.font(Theme.BODY);
        content.color(Theme.TEXT);
        body.add(content);

        List<Comment> comments = DataManager.getInstance().getCommentsForPost(post.getId());
        if (!comments.isEmpty()) {
            Surface commentBox = new Surface(Theme.BG_SOFT, Theme.RADIUS_M);
            commentBox.setLayout(new BoxLayout(commentBox, BoxLayout.Y_AXIS));
            commentBox.setBorder(new EmptyBorder(9, 12, 9, 12));
            int shown = Math.min(2, comments.size());
            for (int i = 0; i < shown; i++) {
                Comment comment = comments.get(i);
                User commenter = DataManager.getInstance().getUserById(comment.getAuthorId());
                String commenterName = commenter == null ? "Someone" : commenter.getName();
                JLabel line = new JLabel("<html><b>" + html(commenterName) + "</b>&nbsp; " + html(comment.getContent()) + "</html>");
                line.setFont(Theme.SMALL);
                line.setForeground(Theme.TEXT_SECONDARY);
                commentBox.add(line);
                if (i < shown - 1) {
                    commentBox.add(UI.gap(4));
                }
            }
            body.add(commentBox);
        }
        card.add(body, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);
        boolean liked = currentUser != null && post.isLikedBy(currentUser.getId());
        ReactionButton like = new ReactionButton(Icon.Glyph.HEART, post.getLikeCount(), liked, Theme.PINK);
        like.addActionListener(e -> toggleLike(post));
        ReactionButton comment = new ReactionButton(Icon.Glyph.COMMENT, post.getCommentCount(), false,
                Theme.ACCENT);
        comment.addActionListener(e -> addComment(post));
        actions.add(like);
        actions.add(comment);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void toggleLike(Post post) {
        User currentUser = DataManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            return;
        }
        if (post.isLikedBy(currentUser.getId())) {
            post.removeLike(currentUser.getId());
        } else {
            post.addLike(currentUser.getId());
            if (!post.getAuthorId().equals(currentUser.getId())) {
                DataManager.getInstance().addNotification(new Notification("N" + System.nanoTime(),
                        post.getAuthorId(), "LIKE", currentUser.getName() + " liked your post", post.getId()));
            }
        }
        DataManager.getInstance().savePosts();
        refresh();
    }

    private void addComment(Post post) {
        User currentUser = DataManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            return;
        }
        String text = Dialogs.prompt(this, "Add a comment", "Join the conversation on this post.",
                "", "Write a comment...");
        if (text == null || text.isBlank()) {
            return;
        }
        Comment comment = new Comment("C" + System.nanoTime(), post.getId(), currentUser.getId(), text.trim());
        DataManager.getInstance().addComment(post.getId(), comment);
        if (!post.getAuthorId().equals(currentUser.getId())) {
            DataManager.getInstance().addNotification(new Notification("N" + System.nanoTime(),
                    post.getAuthorId(), "COMMENT", currentUser.getName() + " commented on your post", post.getId()));
        }
        refresh();
    }

    private void deletePost(Post post) {
        if (Dialogs.confirm(this, "Delete this post?", "This removes the post and its comments from your feed.",
                "Delete", true)) {
            DataManager.getInstance().deletePost(post.getId());
            refresh();
        }
    }

    private void rebuildRail() {
        User user = DataManager.getInstance().getCurrentUser();
        rail.removeAll();
        if (user == null) {
            return;
        }

        Surface people = railCard("People to follow", "Suggestions for you",
                navigator == null ? null : () -> navigator.accept("explore"));
        List<User> suggested = RecommendationEngine.getUserRecommendations(user,
                DataManager.getInstance().getUsers(), 3);
        JPanel peopleList = UI.vbox(0);
        if (suggested.isEmpty()) {
            peopleList.add(UI.label("You're following everyone already.", Theme.SMALL, Theme.TEXT_TERTIARY));
        }
        for (User person : suggested) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(7, 0, 7, 0));
            row.add(new Avatar(person.getName(), 34), BorderLayout.WEST);
            JPanel copy = UI.vbox(1);
            copy.add(UI.label(person.getName(), Theme.SMALL_MEDIUM, Theme.TEXT));
            copy.add(UI.label(prettify(person.getUserType()), Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
            row.add(copy, BorderLayout.CENTER);
            Button follow = new Button("Follow", Button.Variant.SOFT).compact(true);
            follow.addActionListener(e -> {
                DataManager.getInstance().followUser(user.getId(), person.getId());
                refresh();
            });
            row.add(follow, BorderLayout.EAST);
            peopleList.add(row);
        }
        people.add(peopleList, BorderLayout.CENTER);
        rail.add(people);
        rail.add(UI.gap(14));

        Surface trends = railCard("Trending", "Across campus today",
                navigator == null ? null : () -> navigator.accept("discover"));
        JPanel tags = UI.vbox(0);
        List<String> trending = TrendingAnalyzer.getTrendingHashtags(DataManager.getInstance().getAllPosts(), 5);
        if (trending.isEmpty()) {
            tags.add(UI.label("No trends yet. Start one with a hashtag.", Theme.SMALL, Theme.TEXT_TERTIARY));
        } else {
            int rank = 1;
            for (String tag : trending) {
                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setOpaque(false);
                row.setBorder(new EmptyBorder(6, 0, 6, 0));
                row.add(rankBadge(rank), BorderLayout.WEST);
                JPanel copy = UI.vbox(1);
                copy.add(UI.label("#" + tag, Theme.SMALL_MEDIUM, Theme.TEXT));
                copy.add(UI.label("Trending on campus", Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
                row.add(copy, BorderLayout.CENTER);
                tags.add(row);
                rank++;
            }
        }
        trends.add(tags, BorderLayout.CENTER);
        rail.add(trends);
        rail.add(UI.gap(14));

        Surface events = railCard("Coming up", "Next on campus",
                navigator == null ? null : () -> navigator.accept("events"));
        JPanel eventList = UI.vbox(0);
        List<Event> upcoming = DataManager.getInstance().getEvents().stream().limit(3).toList();
        if (upcoming.isEmpty()) {
            eventList.add(UI.label("Nothing scheduled yet.", Theme.SMALL, Theme.TEXT_TERTIARY));
        }
        for (Event event : upcoming) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(6, 0, 6, 0));
            Surface date = new Surface(Theme.ACCENT_SOFT, Theme.RADIUS_M);
            date.setLayout(new GridLayout(2, 1));
            date.setPreferredSize(new Dimension(42, 42));
            JLabel month = UI.label(event.getDateTime().getMonth().name().substring(0, 3), Theme.FOOTNOTE,
                    Theme.ACCENT);
            JLabel day = UI.label(String.valueOf(event.getDateTime().getDayOfMonth()), Theme.SMALL_MEDIUM,
                    Theme.ACCENT);
            month.setHorizontalAlignment(SwingConstants.CENTER);
            day.setHorizontalAlignment(SwingConstants.CENTER);
            date.add(month);
            date.add(day);
            row.add(date, BorderLayout.WEST);
            JPanel copy = UI.vbox(1);
            copy.add(UI.label(event.getName(), Theme.SMALL_MEDIUM, Theme.TEXT));
            copy.add(UI.label(event.getLocation(), Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
            row.add(copy, BorderLayout.CENTER);
            eventList.add(row);
        }
        events.add(eventList, BorderLayout.CENTER);
        rail.add(events);

        rail.revalidate();
        rail.repaint();
    }

    private Surface railCard(String title, String subtitle, Runnable seeAll) {
        Surface card = UI.card();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 14, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel copy = UI.vbox(2);
        copy.add(UI.label(title, Theme.SUBHEAD, Theme.TEXT));
        copy.add(UI.label(subtitle, Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        head.add(copy, BorderLayout.WEST);
        if (seeAll != null) {
            Button all = new Button("See all", Button.Variant.GHOST).compact(true);
            all.addActionListener(e -> seeAll.run());
            head.add(all, BorderLayout.EAST);
        }
        card.add(head, BorderLayout.NORTH);
        return card;
    }

    private JComponent rankBadge(int rank) {
        Surface badge = new Surface(Theme.BG_SOFT, Theme.RADIUS_S);
        badge.setLayout(new GridBagLayout());
        badge.setPreferredSize(new Dimension(26, 26));
        JLabel label = UI.label(String.valueOf(rank), Theme.FOOTNOTE, Theme.TEXT_SECONDARY);
        badge.add(label);
        return badge;
    }

    private static String prettify(String value) {
        if (value == null || value.isBlank()) {
            return "Member";
        }
        return value.charAt(0) + value.substring(1).toLowerCase();
    }

    private static String html(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static final class ComposerArea extends JTextArea {
        private final String hint;

        private ComposerArea(String hint) {
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty()) {
                Graphics2D g = Theme.quality(graphics);
                g.setFont(getFont());
                g.setColor(Theme.TEXT_TERTIARY);
                Insets in = getInsets();
                FontMetrics fm = g.getFontMetrics();
                g.drawString(hint, in.left, in.top + fm.getAscent());
                g.dispose();
            }
        }
    }

    private static final class ReactionButton extends JComponent {
        private final Icon.Glyph glyph;
        private final Color activeColor;
        private int count;
        private boolean active;
        private boolean hover;

        private ReactionButton(Icon.Glyph glyph, int count, boolean active, Color activeColor) {
            this.glyph = glyph;
            this.count = count;
            this.active = active;
            this.activeColor = activeColor;
            setFont(Theme.SMALL_MEDIUM);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(66, 32));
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
                        listener.actionPerformed(new java.awt.event.ActionEvent(ReactionButton.this, 0, "click"));
                    }
                }
            });
        }

        private void addActionListener(java.awt.event.ActionListener listener) {
            listenerList.add(java.awt.event.ActionListener.class, listener);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Theme.quality(graphics);
            if (hover) {
                g.setColor(Theme.HOVER);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            Color ink = active ? activeColor : (hover ? Theme.TEXT : Theme.TEXT_SECONDARY);
            Icon.paint(g, glyph, 9, (getHeight() - 17) / 2, 17, ink, active);
            g.setFont(getFont());
            g.setColor(ink);
            FontMetrics fm = g.getFontMetrics();
            String label = String.valueOf(count);
            g.drawString(label, 33, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}


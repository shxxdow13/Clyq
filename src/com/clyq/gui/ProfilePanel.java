package com.clyq.gui;

import com.clyq.core.*;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** The signed-in member's profile, posts and interests. */
public class ProfilePanel extends Page implements Refreshable {
    private final Avatar avatar;
    private final JLabel nameLabel;
    private final JLabel emailLabel;
    private final Pill rolePill;
    private final WrapLabel bioLabel;
    private final JLabel followersValue;
    private final JLabel followingValue;
    private final JLabel postsValue;

    private final CardLayout cards = new CardLayout();
    private final JPanel view = new JPanel(cards);
    private final ResponsiveGrid postsGrid;
    private final ResponsiveGrid interestsGrid;
    private final JLabel postsMeta;

    public ProfilePanel() {
        super("Profile", "Your space on Clyq.");
        Button edit = new Button("Edit profile", Button.Variant.SECONDARY, Icon.Glyph.EDIT);
        edit.addActionListener(e -> editProfile());
        actions(edit);

        JPanel content = UI.vbox(0);
        content.setBorder(new EmptyBorder(2, 0, 12, 0));

        Surface header = UI.card();
        header.setLayout(new BorderLayout(18, 0));
        header.setBorder(new EmptyBorder(22, 22, 20, 22));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        avatar = new Avatar("Clyq", 76, true);
        header.add(UI.pinNorth(avatar), BorderLayout.WEST);

        JPanel identity = UI.vbox(8);
        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        nameRow.setOpaque(false);
        nameLabel = UI.label("Name", Theme.TITLE, Theme.TEXT);
        rolePill = new Pill("Student", Theme.ACCENT, Theme.ACCENT_SOFT);
        nameRow.add(nameLabel);
        nameRow.add(rolePill);
        identity.add(nameRow);
        emailLabel = UI.label("email@university.edu", Theme.SMALL, Theme.TEXT_TERTIARY);
        identity.add(emailLabel);
        bioLabel = new WrapLabel("No bio yet.");
        bioLabel.font(Theme.BODY);
        bioLabel.color(Theme.TEXT_SECONDARY);
        identity.add(bioLabel);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 4));
        stats.setOpaque(false);
        followersValue = UI.label("0", Theme.HEADLINE, Theme.TEXT);
        followingValue = UI.label("0", Theme.HEADLINE, Theme.TEXT);
        postsValue = UI.label("0", Theme.HEADLINE, Theme.TEXT);
        stats.add(stat(followersValue, "Followers"));
        stats.add(stat(followingValue, "Following"));
        stats.add(stat(postsValue, "Posts"));
        identity.add(stats);
        header.add(identity, BorderLayout.CENTER);

        content.add(header);
        content.add(UI.gap(18));

        SegmentedControl tabs = new SegmentedControl("Posts", "Interests");
        tabs.setAlignmentX(Component.LEFT_ALIGNMENT);
        tabs.setMaximumSize(new Dimension(280, 40));
        content.add(tabs);
        content.add(UI.gap(14));

        view.setOpaque(false);
        view.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel postsPane = UI.vbox(0);
        postsMeta = UI.label("", Theme.SMALL, Theme.TEXT_TERTIARY);
        postsMeta.setBorder(new EmptyBorder(0, 2, 10, 0));
        postsPane.add(postsMeta);
        postsGrid = new ResponsiveGrid(300, 2, 12);
        postsPane.add(postsGrid);
        view.add(postsPane, "posts");

        JPanel interestsPane = UI.vbox(0);
        JPanel interestsHead = new JPanel(new BorderLayout());
        interestsHead.setOpaque(false);
        interestsHead.add(UI.label("Your interests", Theme.HEADLINE, Theme.TEXT), BorderLayout.WEST);
        Button add = new Button("Add interest", Button.Variant.SOFT, Icon.Glyph.PLUS).compact(true);
        add.addActionListener(e -> addInterest());
        interestsHead.add(add, BorderLayout.EAST);
        interestsHead.setBorder(new EmptyBorder(0, 2, 10, 0));
        interestsPane.add(interestsHead);
        interestsGrid = new ResponsiveGrid(240, 3, 10);
        interestsPane.add(interestsGrid);
        view.add(interestsPane, "interests");

        tabs.addChangeListener(e -> cards.show(view, tabs.getSelectedIndex() == 0 ? "posts" : "interests"));
        cards.show(view, "posts");

        content.add(view);
        body(Scroll.of(content));
        refresh();
    }

    private JComponent stat(JLabel value, String label) {
        JPanel panel = UI.vbox(0);
        panel.add(value);
        panel.add(UI.label(label, Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        return panel;
    }

    @Override
    public void refresh() {
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        avatar.seed(me.getName());
        nameLabel.setText(me.getName());
        emailLabel.setText(me.getEmail());
        rolePill.setText(prettify(me.getUserType()));
        rolePill.colors(Theme.ACCENT, Theme.ACCENT_SOFT);
        String bio = me.getBio() == null || me.getBio().isBlank() ? "Add a short bio to introduce yourself."
                : me.getBio();
        bioLabel.text(bio);

        followersValue.setText(String.valueOf(me.getFollowerCount()));
        followingValue.setText(String.valueOf(me.getFollowingCount()));

        List<Post> myPosts = DataManager.getInstance().getPostsByUser(me.getId());
        postsValue.setText(String.valueOf(myPosts.size()));
        postsMeta.setText(myPosts.size() + (myPosts.size() == 1 ? " post" : " posts")
                + " Â· visible to your campus");

        postsGrid.removeAll();
        if (myPosts.isEmpty()) {
            postsGrid.add(UI.emptyState(Icon.Glyph.EDIT, "Nothing here yet",
                    "Your posts will appear on your profile."));
        } else {
            for (Post post : myPosts) {
                postsGrid.add(postCard(post));
            }
        }
        postsGrid.revalidate();
        postsGrid.repaint();

        interestsGrid.removeAll();
        if (me.getInterests().isEmpty()) {
            interestsGrid.add(UI.emptyState(Icon.Glyph.SPARKLES, "No interests yet",
                    "Add subjects, hobbies and skills to meet similar people."));
        } else {
            for (Interest interest : me.getInterests()) {
                interestsGrid.add(interestCard(me, interest));
            }
        }
        interestsGrid.revalidate();
        interestsGrid.repaint();
    }

    private JComponent postCard(Post post) {
        Surface card = UI.card();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 14, 16));
        card.setPreferredSize(new Dimension(300, 168));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UI.label(post.getTimestamp().format(DateTimeFormatter.ofPattern("MMM d, HH:mm")),
                Theme.FOOTNOTE, Theme.TEXT_TERTIARY), BorderLayout.WEST);
        head.add(new Pill(post.getPrivacy() == null ? "Public" : prettify(post.getPrivacy()),
                Theme.TEXT_TERTIARY, Theme.BG_SOFT), BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        WrapLabel content = new WrapLabel(post.getContent());
        content.font(Theme.BODY);
        content.color(Theme.TEXT);
        card.add(content, BorderLayout.CENTER);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        stats.setOpaque(false);
        stats.add(new StatChip(Icon.Glyph.HEART, post.getLikeCount(), Theme.PINK));
        stats.add(new StatChip(Icon.Glyph.COMMENT, post.getCommentCount(), Theme.ACCENT));
        card.add(stats, BorderLayout.SOUTH);
        return card;
    }

    private JComponent interestCard(User me, Interest interest) {
        Surface card = new Surface(Theme.BG_SOFT, Theme.RADIUS_M).border(Theme.SEPARATOR);
        card.setLayout(new BorderLayout(10, 0));
        card.setBorder(new EmptyBorder(11, 13, 11, 9));
        card.setPreferredSize(new Dimension(220, 58));

        JPanel copy = UI.vbox(2);
        copy.add(UI.label(interest.getName(), Theme.BODY_MEDIUM, Theme.TEXT));
        copy.add(UI.label(interest.getCategory(), Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        card.add(copy, BorderLayout.CENTER);

        Button remove = new Button("", Button.Variant.GHOST, Icon.Glyph.CLOSE).compact(true);
        remove.setBorder(new EmptyBorder(4, 6, 4, 6));
        remove.setToolTipText("Remove interest");
        remove.addActionListener(e -> {
            me.removeInterest(interest);
            DataManager.getInstance().saveUsers();
            refresh();
        });
        card.add(remove, BorderLayout.EAST);
        return card;
    }

    private void addInterest() {
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        String[] values = Dialogs.form(this, "Add interest", "Help people find what you care about.",
                new String[] { "Interest", "Category" },
                new String[] { "e.g. Photography", "Hobby, Skill or Subject" },
                new String[] { "", "" });
        if (values == null) {
            return;
        }
        String name = values[0].trim();
        if (name.isEmpty()) {
            Dialogs.alert(this, "Name required", "Give your interest a name to continue.");
            return;
        }
        String category = values[1].trim().isEmpty() ? "Other" : values[1].trim();
        me.addInterest(new Interest(name, category));
        DataManager.getInstance().saveUsers();
        refresh();
    }

    private void editProfile() {
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        JDialog dialog = new JDialog((Window) SwingUtilities.getWindowAncestor(this), "Edit profile",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        JPanel shell = new JPanel(new BorderLayout(0, 14));
        shell.setBackground(Theme.CARD);
        shell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.SEPARATOR_STRONG, 1),
                new EmptyBorder(22, 24, 20, 24)));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel copy = UI.vbox(3);
        copy.add(UI.label("Edit profile", Theme.TITLE, Theme.TEXT));
        copy.add(UI.label("Tell your campus who you are.", Theme.SMALL, Theme.TEXT_SECONDARY));
        header.add(copy, BorderLayout.CENTER);
        Button close = new Button("", Button.Variant.GHOST, Icon.Glyph.CLOSE).compact(true);
        close.setBorder(new EmptyBorder(6, 8, 6, 8));
        close.addActionListener(e -> dialog.dispose());
        header.add(close, BorderLayout.EAST);
        shell.add(header, BorderLayout.NORTH);

        JTextArea bioArea = new JTextArea(me.getBio() == null ? "" : me.getBio());
        bioArea.setFont(Theme.BODY);
        bioArea.setForeground(Theme.TEXT);
        bioArea.setCaretColor(Theme.ACCENT);
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        bioArea.setOpaque(false);
        bioArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        Surface field = new Surface(Theme.BG_SOFT, Theme.RADIUS_M).border(Theme.SEPARATOR_STRONG);
        field.setLayout(new BorderLayout());
        field.add(bioArea, BorderLayout.CENTER);
        field.setPreferredSize(new Dimension(420, 140));
        shell.add(field, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel tip = UI.label("Your bio is visible to people on campus.", Theme.FOOTNOTE, Theme.TEXT_TERTIARY);
        footer.add(tip, BorderLayout.WEST);
        JPanel buttons = UI.hboxRight(8);
        Button cancel = new Button("Cancel", Button.Variant.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        Button save = new Button("Save changes", Button.Variant.PRIMARY);
        save.addActionListener(e -> {
            me.setBio(bioArea.getText().trim());
            DataManager.getInstance().saveUsers();
            refresh();
            dialog.dispose();
        });
        buttons.add(cancel);
        buttons.add(save);
        footer.add(buttons, BorderLayout.EAST);
        shell.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(shell);
        dialog.pack();
        dialog.setSize(Math.max(470, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private static String prettify(String value) {
        if (value == null || value.isBlank()) {
            return "Member";
        }
        return value.charAt(0) + value.substring(1).toLowerCase();
    }

    private static final class StatChip extends JComponent {
        private final Icon.Glyph glyph;
        private final int count;
        private final Color ink;

        private StatChip(Icon.Glyph glyph, int count, Color ink) {
            this.glyph = glyph;
            this.count = count;
            this.ink = ink;
            setFont(Theme.SMALL_MEDIUM);
            setPreferredSize(new Dimension(52, 20));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Theme.quality(graphics);
            Icon.paint(g, glyph, 0, 2, 16, Theme.TEXT_TERTIARY, false);
            g.setFont(getFont());
            g.setColor(Theme.TEXT_SECONDARY);
            g.drawString(String.valueOf(count), 21, 15);
            g.dispose();
        }
    }
}


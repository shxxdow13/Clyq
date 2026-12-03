package com.clyq.gui;

import com.clyq.ai.RecommendationEngine;
import com.clyq.ai.SmartSearch;
import com.clyq.core.*;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class ExplorePanel extends Page implements Refreshable {
    private final Field searchField;
    private final JLabel resultCount;
    private final JPanel content;
    private final ResponsiveGrid suggestionsGrid;
    private final JPanel suggestionsSection;
    private final ResponsiveGrid peopleGrid;
    private final JPanel peopleSection;
    private final Timer debounce;

    public ExplorePanel() {
        super("Explore", "Find people, follow interests, and grow your campus circle.");

        Surface searchCard = UI.card();
        searchCard.setLayout(new BorderLayout(10, 0));
        searchCard.setBorder(new EmptyBorder(14, 16, 14, 14));

        searchField = new Field("Search by name, email, or interest", Icon.Glyph.SEARCH);
        searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        searchCard.add(searchField, BorderLayout.CENTER);

        Button search = new Button("Search", Button.Variant.PRIMARY);
        search.addActionListener(e -> performSearch());
        searchCard.add(search, BorderLayout.EAST);

        JPanel top = UI.vbox(0);
        top.add(searchCard);
        top.add(UI.gap(10));
        resultCount = UI.label("Showing everyone", Theme.SMALL, Theme.TEXT_TERTIARY);
        resultCount.setBorder(new EmptyBorder(0, 4, 0, 0));
        top.add(resultCount);
        body(top, BorderLayout.NORTH);

        content = UI.vbox(0);
        content.setBorder(new EmptyBorder(4, 0, 10, 0));

        suggestionsSection = UI.vbox(0);
        JPanel suggestedHead = Page.sectionHeader("Suggested for you", null, null);
        suggestedHead.setBorder(new EmptyBorder(4, 0, 10, 0));
        suggestionsSection.add(suggestedHead);
        suggestionsGrid = new ResponsiveGrid(310, 2, 14);
        suggestionsSection.add(suggestionsGrid);
        suggestionsSection.add(UI.gap(22));
        content.add(suggestionsSection);

        peopleSection = UI.vbox(0);
        JPanel peopleHead = Page.sectionHeader("Campus people", null, null);
        peopleHead.setBorder(new EmptyBorder(4, 0, 10, 0));
        peopleSection.add(peopleHead);
        peopleGrid = new ResponsiveGrid(260, 3, 14);
        peopleSection.add(peopleGrid);
        content.add(peopleSection);

        JScrollPane scroll = Scroll.of(content);
        body(scroll, BorderLayout.CENTER);

        debounce = new Timer(240, e -> performSearch());
        debounce.setRepeats(false);
        UI.onDocumentChange(searchField, debounce::restart);
        searchField.addActionListener(e -> performSearch());

        refresh();
    }

    private void body(Component component, String constraint) {
        bodyPanel().add(component, constraint);
    }

    @Override
    public void refresh() {
        User user = DataManager.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        performSearch();
    }

    private void performSearch() {
        User currentUser = DataManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            return;
        }
        debounce.stop();
        String query = searchField.getText().trim();
        List<User> allUsers = DataManager.getInstance().getUsers();

        suggestionsGrid.removeAll();
        peopleGrid.removeAll();

        if (!query.isEmpty()) {
            suggestionsSection.setVisible(false);
            List<User> results = SmartSearch.searchUsers(query, allUsers, 50).stream()
                    .filter(u -> !u.getId().equals(currentUser.getId()))
                    .collect(Collectors.toList());
            resultCount.setText(results.isEmpty() ? "No matches for \"" + query + "\""
                    : results.size() + " people matching \"" + query + "\"");
            if (results.isEmpty()) {
                peopleGrid.add(UI.emptyState(Icon.Glyph.SEARCH, "No one found",
                        "Try a name, an interest, or a different spelling."));
            } else {
                for (User person : results) {
                    peopleGrid.add(personCard(person));
                }
            }
            peopleSection.setVisible(true);
        } else {
            List<User> recommended = RecommendationEngine.getUserRecommendations(currentUser, allUsers, 4);
            suggestionsSection.setVisible(!recommended.isEmpty());
            for (User person : recommended) {
                suggestionsGrid.add(personCard(person));
            }

            List<User> others = allUsers.stream()
                    .filter(u -> !u.getId().equals(currentUser.getId()) && !recommended.contains(u))
                    .collect(Collectors.toList());
            for (User person : others) {
                peopleGrid.add(personCard(person));
            }
            if (others.isEmpty()) {
                peopleGrid.add(UI.emptyState(Icon.Glyph.USERS, "You've found everyone",
                        "You're already connected to all campus members."));
            }
            int total = recommended.size() + others.size();
            resultCount.setText(total + " people on campus");
        }

        suggestionsGrid.revalidate();
        suggestionsGrid.repaint();
        peopleGrid.revalidate();
        peopleGrid.repaint();
        content.revalidate();
        content.repaint();
    }

    private JComponent personCard(User person) {
        User currentUser = DataManager.getInstance().getCurrentUser();
        boolean following = currentUser != null && currentUser.isFollowing(person.getId());

        Surface card = UI.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 16, 15, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        head.add(new Avatar(person.getName(), 46, true), BorderLayout.WEST);

        JPanel copy = UI.vbox(3);
        copy.add(UI.label(person.getName(), Theme.BODY_MEDIUM, Theme.TEXT));
        copy.add(UI.label(person.getEmail(), Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        head.add(copy, BorderLayout.CENTER);
        head.add(new Pill(prettify(person.getUserType()), Theme.ACCENT, Theme.ACCENT_SOFT), BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        JPanel details = UI.vbox(7);
        String interests = person.getInterests().isEmpty() ? "No interests added yet"
                : person.getInterests().stream().limit(3).map(Interest::getName)
                        .collect(Collectors.joining(" Â· "));
        WrapLabel interestLine = new WrapLabel(interests);
        interestLine.font(Theme.SMALL);
        interestLine.color(Theme.TEXT_SECONDARY);
        details.add(interestLine);
        details.add(UI.label(person.getFollowerCount() + " followers Â· " + person.getFollowingCount()
                + " following", Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        card.add(details, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(UI.label(following ? "Following" : "Not following yet", Theme.FOOTNOTE,
                following ? Theme.GREEN : Theme.TEXT_TERTIARY), BorderLayout.WEST);
        Button follow = new Button(following ? "Following" : "Follow",
                following ? Button.Variant.SECONDARY : Button.Variant.SOFT);
        follow.setName("follow");
        follow.addActionListener(e -> {
            if (currentUser == null) {
                return;
            }
            if (currentUser.isFollowing(person.getId())) {
                DataManager.getInstance().unfollowUser(currentUser.getId(), person.getId());
            } else {
                DataManager.getInstance().followUser(currentUser.getId(), person.getId());
            }
            refresh();
        });
        footer.add(follow, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private static String prettify(String value) {
        if (value == null || value.isBlank()) {
            return "Member";
        }
        return value.charAt(0) + value.substring(1).toLowerCase();
    }
}


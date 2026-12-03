package com.clyq.gui;

import com.clyq.core.*;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Campus clubs and communities, rebuilt on the Clyq design system. */
public class GroupsPanel extends Page implements Refreshable {
    private final JPanel list;

    public GroupsPanel() {
        super("Groups", "Clubs, councils, and communities across campus.");
        Button create = new Button("New group", Button.Variant.PRIMARY, Icon.Glyph.PLUS);
        create.addActionListener(e -> createGroup());
        actions(create);

        list = UI.vbox(0);
        list.setBorder(new EmptyBorder(2, 0, 10, 0));
        body(Scroll.of(list));
        refresh();
    }

    @Override
    public void refresh() {
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        list.removeAll();
        Map<String, Group> groups = DataManager.getInstance().getGroups();

        if (groups.isEmpty()) {
            list.add(UI.emptyState(Icon.Glyph.USERS, "No groups yet",
                    "Create the first community for your campus."));
        } else {
            for (Group group : groups.values()) {
                list.add(groupCard(group, me));
                list.add(UI.gap(12));
            }
        }
        list.revalidate();
        list.repaint();
    }

    private JComponent groupCard(Group group, User me) {
        boolean member = group.getMemberIds().contains(me.getId());
        boolean council = group.isCouncil(me.getId());
        boolean faculty = group.isFacultyIncharge(me.getId());
        boolean requested = DataManager.getInstance().getGroupRequestsForUser(me.getId()).stream()
                .anyMatch(r -> r.getGroupId().equals(group.getId()) && r.isPending());

        Surface card = UI.card();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 18, 16, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel head = new JPanel(new BorderLayout(14, 0));
        head.setOpaque(false);
        head.add(UI.iconTile(Icon.Glyph.USERS, Theme.ACCENT_SOFT, Theme.ACCENT, 46), BorderLayout.WEST);

        JPanel info = UI.vbox(5);
        info.add(UI.label(group.getName(), Theme.HEADLINE, Theme.TEXT));
        String description = group.getDescription() == null || group.getDescription().isBlank()
                ? "No description yet."
                : group.getDescription();
        WrapLabel desc = new WrapLabel(description);
        desc.font(Theme.SMALL);
        desc.color(Theme.TEXT_SECONDARY);
        info.add(desc);

        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        meta.setOpaque(false);
        meta.add(new Pill(group.getMemberIds().size() + " members", Theme.TEXT_SECONDARY, Theme.HOVER));
        if (faculty) {
            meta.add(new Pill("Faculty", Theme.ORANGE, Theme.ORANGE_SOFT));
        } else if (council) {
            meta.add(new Pill("Council", Theme.PURPLE, Theme.PURPLE_SOFT));
        }
        if (member) {
            meta.add(new Pill("Joined", Theme.GREEN, Theme.GREEN_SOFT));
        }
        info.add(meta);
        head.add(info, BorderLayout.CENTER);
        card.add(head, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        if (faculty) {
            Button manage = new Button("Manage council", Button.Variant.SECONDARY).compact(true);
            manage.addActionListener(e -> showCouncilManagement(group));
            actions.add(manage);
        }
        if (council || faculty) {
            int pending = DataManager.getInstance().getPendingRequestsForGroup(group.getId()).size();
            Button requests = new Button("Requests" + (pending > 0 ? " (" + pending + ")" : ""),
                    Button.Variant.SECONDARY).compact(true);
            requests.addActionListener(e -> showPendingRequests(group));
            actions.add(requests);
        }
        if (member) {
            Button joined = new Button("Joined", Button.Variant.SOFT).compact(true);
            joined.setEnabled(false);
            actions.add(joined);
        } else if (requested) {
            Button pending = new Button("Requested", Button.Variant.SOFT).compact(true);
            pending.setEnabled(false);
            actions.add(pending);
        } else {
            Button join = new Button("Request to join", Button.Variant.PRIMARY).compact(true);
            join.addActionListener(e -> requestToJoin(group));
            actions.add(join);
        }

        if (actions.getComponentCount() == 0) {
            card.add(UI.label(member ? "You're a member." : "Open to join requests.", Theme.SMALL,
                    Theme.TEXT_TERTIARY), BorderLayout.SOUTH);
        } else {
            card.add(actions, BorderLayout.SOUTH);
        }
        return card;
    }

    private void requestToJoin(Group group) {
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        boolean already = DataManager.getInstance().getGroupRequestsForUser(me.getId()).stream()
                .anyMatch(r -> r.getGroupId().equals(group.getId()) && r.isPending());
        if (already) {
            Dialogs.alert(this, "Already requested", "You've already asked to join this group.");
            return;
        }
        DataManager.getInstance().addGroupRequest(
                new GroupRequest("GR" + System.currentTimeMillis(), group.getId(), me.getId()));
        Dialogs.alert(this, "Request sent", "The council for " + group.getName() + " will review your request.");
        refresh();
    }

    private void createGroup() {
        String[] values = Dialogs.form(this, "New group", "Start a space for your community.",
                new String[] { "Group name", "Description" },
                new String[] { "e.g. Robotics Club", "What is this group about?" },
                new String[] { "", "" });
        if (values == null) {
            return;
        }
        String name = values[0].trim();
        String description = values[1].trim();
        if (name.isEmpty()) {
            Dialogs.alert(this, "Name required", "Give your group a name to continue.");
            return;
        }
        User me = DataManager.getInstance().getCurrentUser();
        Group group = new Group("G" + System.currentTimeMillis(), name, description);
        if (me != null) {
            group.addMember(me.getId());
            if ("TEACHER".equalsIgnoreCase(me.getUserType())) {
                group.setFacultyIncharge(me.getId());
                group.addCouncilMember(me.getId());
            }
        }
        DataManager.getInstance().addGroup(group);
        refresh();
    }

    private void showPendingRequests(Group group) {
        List<GroupRequest> requests = DataManager.getInstance().getPendingRequestsForGroup(group.getId());
        JDialog dialog = new JDialog((Window) SwingUtilities.getWindowAncestor(this), "Join requests",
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
        copy.add(UI.label("Join requests", Theme.TITLE, Theme.TEXT));
        copy.add(UI.label(group.getName() + " Â· review who wants in.", Theme.SMALL, Theme.TEXT_SECONDARY));
        header.add(copy, BorderLayout.CENTER);
        Button close = new Button("", Button.Variant.GHOST, Icon.Glyph.CLOSE).compact(true);
        close.setBorder(new EmptyBorder(6, 8, 6, 8));
        close.addActionListener(e -> dialog.dispose());
        header.add(close, BorderLayout.EAST);
        shell.add(header, BorderLayout.NORTH);

        JPanel rows = UI.vbox(0);
        if (requests.isEmpty()) {
            rows.add(UI.emptyState(Icon.Glyph.CHECK, "All caught up",
                    "No one is waiting for approval right now."));
        } else {
            for (GroupRequest request : requests) {
                User user = DataManager.getInstance().getUserById(request.getUserId());
                if (user == null) {
                    continue;
                }
                Surface row = new Surface(Theme.BG_SOFT, Theme.RADIUS_M);
                row.setLayout(new BorderLayout(12, 0));
                row.setBorder(new EmptyBorder(10, 12, 10, 10));
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

                row.add(new Avatar(user.getName(), 38), BorderLayout.WEST);
                JPanel who = UI.vbox(2);
                who.add(UI.label(user.getName(), Theme.BODY_MEDIUM, Theme.TEXT));
                who.add(UI.label(user.getEmail(), Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
                row.add(who, BorderLayout.CENTER);

                JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
                controls.setOpaque(false);
                Button approve = new Button("Approve", Button.Variant.SOFT).compact(true);
                approve.addActionListener(e -> {
                    DataManager.getInstance().approveGroupRequest(request.getId());
                    dialog.dispose();
                    refresh();
                    showPendingRequests(group);
                });
                Button reject = new Button("Decline", Button.Variant.GHOST).compact(true);
                reject.addActionListener(e -> {
                    DataManager.getInstance().rejectGroupRequest(request.getId());
                    dialog.dispose();
                    refresh();
                    showPendingRequests(group);
                });
                controls.add(approve);
                controls.add(reject);
                row.add(controls, BorderLayout.EAST);

                rows.add(row);
                rows.add(UI.gap(8));
            }
        }
        JScrollPane scroll = Scroll.of(rows);
        scroll.setPreferredSize(new Dimension(500, 360));
        shell.add(scroll, BorderLayout.CENTER);

        Button done = new Button("Done", Button.Variant.SECONDARY);
        done.addActionListener(e -> dialog.dispose());
        JPanel footer = UI.hboxRight(0);
        footer.add(done);
        shell.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(shell);
        dialog.pack();
        dialog.setSize(Math.max(440, dialog.getWidth()), Math.max(300, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showCouncilManagement(Group group) {
        JDialog dialog = new JDialog((Window) SwingUtilities.getWindowAncestor(this), "Council",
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
        copy.add(UI.label("Council", Theme.TITLE, Theme.TEXT));
        copy.add(UI.label(group.getName() + " Â· student leadership.", Theme.SMALL, Theme.TEXT_SECONDARY));
        header.add(copy, BorderLayout.CENTER);
        Button close = new Button("", Button.Variant.GHOST, Icon.Glyph.CLOSE).compact(true);
        close.setBorder(new EmptyBorder(6, 8, 6, 8));
        close.addActionListener(e -> dialog.dispose());
        header.add(close, BorderLayout.EAST);
        shell.add(header, BorderLayout.NORTH);

        JPanel rows = UI.vbox(0);
        List<User> councilUsers = new ArrayList<>();
        for (String userId : group.getCouncilMembers()) {
            User user = DataManager.getInstance().getUserById(userId);
            if (user != null) {
                councilUsers.add(user);
            }
        }
        if (councilUsers.isEmpty()) {
            rows.add(UI.emptyState(Icon.Glyph.USERS, "No council yet",
                    "Add members to lead this group."));
        } else {
            for (User user : councilUsers) {
                Surface row = new Surface(Theme.BG_SOFT, Theme.RADIUS_M);
                row.setLayout(new BorderLayout(12, 0));
                row.setBorder(new EmptyBorder(10, 12, 10, 10));
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
                row.add(new Avatar(user.getName(), 36), BorderLayout.WEST);
                JPanel who = UI.vbox(2);
                who.add(UI.label(user.getName(), Theme.BODY_MEDIUM, Theme.TEXT));
                who.add(UI.label(prettify(user.getUserType()), Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
                row.add(who, BorderLayout.CENTER);
                Button remove = new Button("Remove", Button.Variant.GHOST).compact(true);
                remove.addActionListener(e -> {
                    group.removeCouncilMember(user.getId());
                    DataManager.getInstance().saveGroups();
                    dialog.dispose();
                    showCouncilManagement(group);
                });
                row.add(remove, BorderLayout.EAST);
                rows.add(row);
                rows.add(UI.gap(8));
            }
        }
        JScrollPane scroll = Scroll.of(rows);
        scroll.setPreferredSize(new Dimension(460, 300));
        shell.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        Button add = new Button("Add member", Button.Variant.PRIMARY, Icon.Glyph.PLUS);
        add.addActionListener(e -> {
            dialog.dispose();
            pickCouncilMember(group);
        });
        footer.add(add, BorderLayout.WEST);
        Button done = new Button("Done", Button.Variant.SECONDARY);
        done.addActionListener(e -> dialog.dispose());
        footer.add(done, BorderLayout.EAST);
        shell.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(shell);
        dialog.pack();
        dialog.setSize(Math.max(440, dialog.getWidth()), Math.max(380, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void pickCouncilMember(Group group) {
        List<User> eligible = new ArrayList<>();
        for (String memberId : group.getMemberIds()) {
            if (!group.isCouncil(memberId)) {
                User user = DataManager.getInstance().getUserById(memberId);
                if (user != null) {
                    eligible.add(user);
                }
            }
        }
        JDialog dialog = new JDialog((Window) SwingUtilities.getWindowAncestor(this), "Add council member",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        JPanel shell = new JPanel(new BorderLayout(0, 12));
        shell.setBackground(Theme.CARD);
        shell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.SEPARATOR_STRONG, 1),
                new EmptyBorder(22, 24, 20, 24)));

        JPanel copy = UI.vbox(3);
        copy.add(UI.label("Add to council", Theme.TITLE, Theme.TEXT));
        copy.add(UI.label("Choose a member of " + group.getName() + ".", Theme.SMALL, Theme.TEXT_SECONDARY));
        shell.add(copy, BorderLayout.NORTH);

        JPanel rows = UI.vbox(0);
        if (eligible.isEmpty()) {
            rows.add(UI.emptyState(Icon.Glyph.USERS, "No eligible members",
                    "Everyone in this group is already on the council."));
        } else {
            for (User user : eligible) {
                Surface row = new Surface(Theme.BG_SOFT, Theme.RADIUS_M);
                row.setLayout(new BorderLayout(12, 0));
                row.setBorder(new EmptyBorder(9, 12, 9, 40));
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
                row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                row.add(new Avatar(user.getName(), 34), BorderLayout.WEST);
                JPanel who = UI.vbox(2);
                who.add(UI.label(user.getName(), Theme.BODY_MEDIUM, Theme.TEXT));
                who.add(UI.label(user.getEmail(), Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
                row.add(who, BorderLayout.CENTER);
                row.add(new GlyphView(Icon.Glyph.PLUS, 16, Theme.ACCENT), BorderLayout.EAST);
                row.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        group.addCouncilMember(user.getId());
                        DataManager.getInstance().saveGroups();
                        dialog.dispose();
                        showCouncilManagement(group);
                    }
                });
                rows.add(row);
                rows.add(UI.gap(7));
            }
        }
        JScrollPane scroll = Scroll.of(rows);
        scroll.setPreferredSize(new Dimension(420, 300));
        shell.add(scroll, BorderLayout.CENTER);

        Button cancel = new Button("Cancel", Button.Variant.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        JPanel footer = UI.hboxRight(0);
        footer.add(cancel);
        shell.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(shell);
        dialog.pack();
        dialog.setSize(Math.max(400, dialog.getWidth()), Math.max(320, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private static String prettify(String value) {
        if (value == null || value.isBlank()) {
            return "Member";
        }
        return value.charAt(0) + value.substring(1).toLowerCase();
    }
}


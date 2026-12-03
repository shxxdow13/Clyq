package com.clyq.gui;

import com.clyq.core.DataManager;
import com.clyq.core.Notification;
import com.clyq.core.User;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Notifications presented as calm, scannable activity rows. */
public class NotificationsPanel extends Page implements Refreshable {
    private final JPanel list;

    public NotificationsPanel() {
        super("Notifications", "Everything that needs your attention.");
        Button markRead = new Button("Mark all read", Button.Variant.SECONDARY);
        markRead.addActionListener(e -> markAllAsRead());
        actions(markRead);

        list = UI.vbox(0);
        list.setBorder(new EmptyBorder(2, 0, 10, 0));
        body(Scroll.of(list));
        refresh();
    }

    private void markAllAsRead() {
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        for (Notification notification : DataManager.getInstance().getNotificationsForUser(me.getId())) {
            if (!notification.isRead()) {
                DataManager.getInstance().markNotificationRead(notification.getId());
            }
        }
        refresh();
    }

    @Override
    public void refresh() {
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        list.removeAll();
        List<Notification> notifications = DataManager.getInstance().getNotificationsForUser(me.getId());
        int unread = DataManager.getInstance().getUnreadNotificationCount(me.getId());
        subtitle(unread > 0 ? unread + " unread Â· you're all caught up otherwise."
                : "You're all caught up.");

        if (notifications.isEmpty()) {
            list.add(UI.emptyState(Icon.Glyph.BELL, "No notifications yet",
                    "Likes, comments and follows will show up here."));
        } else {
            for (Notification notification : notifications) {
                list.add(notificationCard(notification));
                list.add(UI.gap(10));
            }
        }
        list.revalidate();
        list.repaint();
    }

    private JComponent notificationCard(Notification notification) {
        boolean unread = !notification.isRead();
        Surface card = UI.card();
        if (unread) {
            card.border(Theme.ACCENT);
        }
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(new EmptyBorder(15, 16, 15, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Icon.Glyph glyph;
        Color tint;
        Color ink;
        String kind;
        switch (notification.getType()) {
            case "LIKE" -> {
                glyph = Icon.Glyph.HEART;
                tint = Theme.PINK_SOFT;
                ink = Theme.PINK;
                kind = "Like";
            }
            case "COMMENT" -> {
                glyph = Icon.Glyph.COMMENT;
                tint = Theme.ACCENT_SOFT;
                ink = Theme.ACCENT;
                kind = "Comment";
            }
            case "FOLLOW" -> {
                glyph = Icon.Glyph.PERSON;
                tint = Theme.GREEN_SOFT;
                ink = Theme.GREEN;
                kind = "Follow";
            }
            case "MENTION" -> {
                glyph = Icon.Glyph.SPARKLES;
                tint = Theme.PURPLE_SOFT;
                ink = Theme.PURPLE;
                kind = "Mention";
            }
            default -> {
                glyph = Icon.Glyph.BELL;
                tint = Theme.ORANGE_SOFT;
                ink = Theme.ORANGE;
                kind = "Activity";
            }
        }
        card.add(UI.iconTile(glyph, tint, ink, 42), BorderLayout.WEST);

        JPanel copy = UI.vbox(3);
        JLabel message = new JLabel(notification.getMessage());
        message.setFont(unread ? Theme.BODY_MEDIUM : Theme.BODY);
        message.setForeground(Theme.TEXT);
        copy.add(message);
        JLabel meta = UI.label(kind + " Â· "
                + notification.getTimestamp().format(DateTimeFormatter.ofPattern("MMM d, HH:mm")),
                Theme.FOOTNOTE, Theme.TEXT_TERTIARY);
        copy.add(meta);
        card.add(copy, BorderLayout.CENTER);

        JPanel right = UI.hboxRight(6);
        if (unread) {
            right.add(new Pill("New", Theme.ACCENT, Theme.ACCENT_SOFT));
        }
        card.add(right, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!notification.isRead()) {
                    DataManager.getInstance().markNotificationRead(notification.getId());
                    refresh();
                }
            }
        });
        return card;
    }
}


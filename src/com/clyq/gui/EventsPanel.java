package com.clyq.gui;

import com.clyq.core.DataManager;
import com.clyq.core.Event;
import com.clyq.core.User;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Upcoming campus events as a responsive card grid. */
public class EventsPanel extends Page implements Refreshable {
    private final ResponsiveGrid grid;

    public EventsPanel() {
        super("Events", "What's happening on campus, all in one place.");
        Button post = new Button("New event", Button.Variant.PRIMARY, Icon.Glyph.PLUS);
        post.addActionListener(e -> postEvent());
        actions(post);

        grid = new ResponsiveGrid(320, 2, 14);
        JPanel wrap = UI.vbox(0);
        wrap.setBorder(new EmptyBorder(2, 0, 12, 0));
        wrap.add(grid);
        body(Scroll.of(wrap));
        refresh();
    }

    @Override
    public void refresh() {
        grid.removeAll();
        List<Event> events = new ArrayList<>(DataManager.getInstance().getEvents());
        if (events.isEmpty()) {
            grid.add(UI.emptyState(Icon.Glyph.CALENDAR, "Nothing scheduled",
                    "Post the first event for your campus."));
        } else {
            for (Event event : events) {
                grid.add(eventCard(event));
            }
        }
        grid.revalidate();
        grid.repaint();
    }

    private JComponent eventCard(Event event) {
        Surface card = UI.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 18, 16, 18));
        card.setMinimumSize(new Dimension(0, 180));

        JPanel head = new JPanel(new BorderLayout(14, 0));
        head.setOpaque(false);

        Surface date = new Surface(Theme.ACCENT_SOFT, Theme.RADIUS_M);
        date.setLayout(new GridLayout(2, 1));
        date.setPreferredSize(new Dimension(58, 62));
        JLabel month = UI.label(event.getDateTime().getMonth().name().substring(0, 3), Theme.SMALL_MEDIUM,
                Theme.ACCENT);
        JLabel day = UI.label(String.valueOf(event.getDateTime().getDayOfMonth()), Theme.TITLE, Theme.ACCENT);
        month.setHorizontalAlignment(SwingConstants.CENTER);
        day.setHorizontalAlignment(SwingConstants.CENTER);
        date.add(month);
        date.add(day);
        head.add(date, BorderLayout.WEST);

        JPanel copy = UI.vbox(3);
        copy.add(UI.label(event.getName(), Theme.HEADLINE, Theme.TEXT));
        User organizer = DataManager.getInstance().getUserById(event.getOrganizerId());
        String host = organizer == null ? "Campus" : "Hosted by " + organizer.getName();
        copy.add(UI.label(host, Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        JLabel when = UI.label(event.getDateTime().format(DateTimeFormatter.ofPattern("EEE Â· HH:mm")),
                Theme.SMALL_MEDIUM, Theme.ACCENT);
        copy.add(when);
        head.add(copy, BorderLayout.CENTER);
        card.add(head, BorderLayout.NORTH);

        String description = event.getDescription() == null || event.getDescription().isBlank()
                ? "More details coming soon."
                : event.getDescription();
        WrapLabel desc = new WrapLabel(description);
        desc.font(Theme.SMALL);
        desc.color(Theme.TEXT_SECONDARY);
        card.add(desc, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        footer.setOpaque(false);
        Pill where = new Pill("  " + event.getLocation(), Theme.TEXT_SECONDARY, Theme.HOVER);
        footer.add(where);
        Button view = new Button("Details", Button.Variant.GHOST).compact(true);
        view.addActionListener(e -> Dialogs.alert(this, event.getName(),
                event.getDescription() + "\n\n" + event.getLocation() + " Â· "
                        + event.getDateTime().format(DateTimeFormatter.ofPattern("EEEE, MMM d 'at' HH:mm"))));
        footer.add(view);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void postEvent() {
        String[] values = Dialogs.form(this, "New event", "Put it on the campus calendar.",
                new String[] { "Event name", "Description", "Location", "Days from now" },
                new String[] { "e.g. Design Night", "What should people expect?", "e.g. Student Hub",
                        "1" },
                new String[] { "", "", "", "1" });
        if (values == null) {
            return;
        }
        String name = values[0].trim();
        if (name.isEmpty()) {
            Dialogs.alert(this, "Name required", "Give your event a name to continue.");
            return;
        }
        String description = values[1].trim();
        String location = values[2].trim().isEmpty() ? "TBD" : values[2].trim();
        int days = 1;
        try {
            days = Math.max(0, Integer.parseInt(values[3].trim()));
        } catch (NumberFormatException ignored) {
        }
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        Event event = new Event("E" + System.currentTimeMillis(), name, description,
                LocalDateTime.now().plusDays(days), location, me.getId());
        DataManager.getInstance().addEvent(event);
        refresh();
    }
}


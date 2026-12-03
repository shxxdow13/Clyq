package com.clyq.gui.screen;

import com.clyq.core.DataManager;
import com.clyq.core.Message;
import com.clyq.core.User;
import com.clyq.net.Actions;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/** The single, campus-wide conversation. */
public class ChatPanel extends Page implements Refreshable {
    private final JPanel messages;
    private final JScrollPane messageScroll;
    private final Field composer;
    private final JLabel hint;

    public ChatPanel() {
        super("Messages", "One conversation for everyone on campus.");

        messages = UI.vbox(0);
        messages.setBorder(new EmptyBorder(18, 18, 10, 18));
        messageScroll = Scroll.of(messages);

        Surface card = UI.card();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(0, 0, 14, 0));
        card.add(messageScroll, BorderLayout.CENTER);

        JPanel input = new JPanel(new BorderLayout(10, 0));
        input.setOpaque(false);
        input.setBorder(new EmptyBorder(12, 14, 0, 14));

        composer = new Field("Message the campus...", Icon.Glyph.CHAT);
        composer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        composer.addActionListener(e -> sendMessage());
        input.add(composer, BorderLayout.CENTER);

        Button send = new Button("Send", Button.Variant.PRIMARY, Icon.Glyph.SEND).compact(true);
        send.addActionListener(e -> sendMessage());
        input.add(send, BorderLayout.EAST);

        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setOpaque(false);
        hint = UI.label("Be kind. Everyone can see this.", Theme.FOOTNOTE, Theme.TEXT_TERTIARY);
        hint.setBorder(new EmptyBorder(0, 2, 0, 0));
        footer.add(input, BorderLayout.NORTH);
        footer.add(hint, BorderLayout.SOUTH);
        card.add(footer, BorderLayout.SOUTH);

        body(card);
        refresh();
    }

    @Override
    public void refresh() {
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        messages.removeAll();
        if (DataManager.getInstance().getMessages().isEmpty()) {
            messages.add(UI.emptyState(Icon.Glyph.CHAT, "Start the conversation",
                    "Share a hello, a question, or something worth talking about."));
        } else {
            for (Message message : DataManager.getInstance().getMessages()) {
                boolean mine = message.getSenderId().equals(me.getId());
                messages.add(row(message, mine));
                messages.add(UI.gap(8));
            }
        }
        messages.revalidate();
        messages.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = messageScroll.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private JComponent row(Message message, boolean mine) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        User sender = DataManager.getInstance().getUserById(message.getSenderId());
        String name = sender == null ? "Campus member" : sender.getName();

        JPanel cluster = new JPanel(new BorderLayout(mine ? 0 : 8, 3));
        cluster.setOpaque(false);

        if (!mine) {
            cluster.add(new Avatar(name, 30), BorderLayout.WEST);
        }

        Surface bubble = new Surface(mine ? Theme.ACCENT : Theme.BG_SOFT,
                mine ? Theme.RADIUS_L : Theme.RADIUS_L);
        if (!mine) {
            bubble.border(Theme.SEPARATOR);
        }
        bubble.setLayout(new BorderLayout(0, 4));
        bubble.setBorder(new EmptyBorder(10, 14, 8, 14));

        JPanel textColumn = UI.vbox(2);
        if (!mine) {
            textColumn.add(UI.label(name, Theme.FOOTNOTE, Theme.ACCENT));
        }

        String content = message.getContent() == null ? "" : message.getContent();
        JLabel text = new JLabel(htmlBlock(content, 340));
        text.setFont(Theme.BODY);
        text.setForeground(mine ? Theme.CARD : Theme.TEXT);
        textColumn.add(text);
        textColumn.add(UI.label(message.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm")),
                Theme.FOOTNOTE, mine ? Theme.alpha(Theme.CARD, 190) : Theme.TEXT_TERTIARY));
        bubble.add(textColumn, BorderLayout.CENTER);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(bubble, mine ? BorderLayout.EAST : BorderLayout.WEST);
        cluster.add(holder, BorderLayout.CENTER);

        row.add(cluster, BorderLayout.CENTER);
        return row;
    }

    private void sendMessage() {
        String content = composer.getText();
        if (content == null || content.trim().isEmpty()) {
            composer.invalid(true);
            hint.setForeground(Theme.RED);
            hint.setText("Write a message before sending.");
            return;
        }
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        Actions.sendChatMessage(me.getId(), content.trim());
        composer.setText("");
        composer.invalid(false);
        hint.setForeground(Theme.TEXT_TERTIARY);
        hint.setText("Be kind. Everyone can see this.");
        refresh();
        composer.requestFocusInWindow();
    }

    private static String htmlBlock(String text, int maxWidth) {
        FontMetrics fm = new JLabel().getFontMetrics(Theme.BODY);
        int natural = Math.min(maxWidth, Math.max(40, fm.stringWidth(text) + 2));
        return "<html><div style='width:" + natural + "px'>" + escape(text) + "</div></html>";
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
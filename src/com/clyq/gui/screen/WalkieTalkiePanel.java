package com.clyq.gui.screen;

import com.clyq.core.DataManager;
import com.clyq.core.User;
import com.clyq.core.WalkieTalkieChannel;
import com.clyq.net.Actions;
import com.clyq.net.NetClient;
import com.clyq.net.VoiceService;
import com.clyq.gui.ui.*;
import com.clyq.gui.ui.Button;
import com.clyq.gui.ui.Icon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Random;

/** Live voice channels with a tactile, hold-to-talk stage. */
public class WalkieTalkiePanel extends Page implements Refreshable {
    private final JPanel split = new JPanel(new BorderLayout(16, 0));
    private final Surface channelsCard;
    private final JPanel channelList;
    private final JLabel statusLabel;
    private final JLabel channelLabel;
    private final TalkButton talkButton;
    private final Waveform waveform;

    private WalkieTalkieChannel currentChannel;
    private String selectedId;
    private Boolean stacked;

    public WalkieTalkiePanel() {
        super("Walkie", "Live voice channels for your circle.");

        channelsCard = UI.card();
        channelsCard.setLayout(new BorderLayout(0, 12));
        channelsCard.setBorder(new EmptyBorder(18, 16, 16, 16));
        channelsCard.setPreferredSize(new Dimension(272, 0));

        JPanel channelsHead = new JPanel(new BorderLayout());
        channelsHead.setOpaque(false);
        JPanel copy = UI.vbox(2);
        copy.add(UI.label("Channels", Theme.HEADLINE, Theme.TEXT));
        copy.add(UI.label("Tap to tune in", Theme.FOOTNOTE, Theme.TEXT_TERTIARY));
        channelsHead.add(copy, BorderLayout.WEST);
        Button create = new Button("", Button.Variant.SOFT, Icon.Glyph.PLUS).compact(true);
        create.setBorder(new EmptyBorder(5, 8, 5, 8));
        create.setToolTipText("Create channel");
        create.addActionListener(e -> createChannel());
        channelsHead.add(create, BorderLayout.EAST);
        channelsCard.add(channelsHead, BorderLayout.NORTH);

        channelList = UI.vbox(0);
        channelsCard.add(Scroll.of(channelList), BorderLayout.CENTER);

        Surface stage = UI.card();
        stage.setLayout(new BorderLayout(0, 10));
        stage.setBorder(new EmptyBorder(22, 22, 20, 22));

        JPanel statusArea = UI.vbox(7);
        statusArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel = UI.label("Choose a channel", Theme.TITLE, Theme.TEXT);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        channelLabel = UI.label("Your mic stays off until you hold the button.",
                Theme.SMALL, Theme.TEXT_TERTIARY);
        channelLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusArea.add(statusLabel);
        statusArea.add(channelLabel);
        stage.add(statusArea, BorderLayout.NORTH);

        waveform = new Waveform();
        talkButton = new TalkButton();
        talkButton.setEnabled(false);
        talkButton.onPress(() -> {
            if (currentChannel == null) {
                return;
            }
            User me = DataManager.getInstance().getCurrentUser();
            boolean live = NetClient.get().isConnected() && me != null
                    && VoiceService.get().start(currentChannel.getId(), me.getId());
            statusLabel.setForeground(Theme.PINK);
            statusLabel.setText(live ? "On air" : "Broadcasting (simulated)");
            channelLabel.setText("Release to stop transmitting.");
            waveform.start();
        });
        talkButton.onRelease(() -> {
            if (currentChannel == null) {
                return;
            }
            VoiceService.get().stop();
            statusLabel.setForeground(Theme.GREEN);
            statusLabel.setText("Connected to " + currentChannel.getName());
            channelLabel.setText("Hold the button to talk again.");
            waveform.stop();
        });
        JPanel stageCenter = new JPanel(new GridBagLayout());
        stageCenter.setOpaque(false);
        stageCenter.add(talkButton);
        stage.add(stageCenter, BorderLayout.CENTER);

        stage.add(waveform, BorderLayout.SOUTH);

        split.setOpaque(false);
        split.add(channelsCard, BorderLayout.WEST);
        split.add(stage, BorderLayout.CENTER);
        body(split);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                applyLayout();
            }

            @Override
            public void componentHidden(java.awt.event.ComponentEvent e) {
                leaveCurrentChannel();
            }
        });
        SwingUtilities.invokeLater(this::applyLayout);
        // The meter also dances when someone else transmits into the channel.
        NetClient.get().addVoiceListener(rate -> SwingUtilities.invokeLater(waveform::pulse));
        refresh();
    }

    private void leaveCurrentChannel() {
        User me = DataManager.getInstance().getCurrentUser();
        if (currentChannel != null && me != null) {
            VoiceService.get().stop();
            Actions.leaveVoiceChannel(me.getId(), currentChannel.getId());
            statusLabel.setForeground(Theme.TEXT);
            statusLabel.setText("Choose a channel");
            channelLabel.setText("Your mic stays off until you hold the button.");
            talkButton.setEnabled(false);
            currentChannel = null;
            selectedId = null;
            refresh();
        }
    }

    private void applyLayout() {
        boolean shouldStack = getWidth() < 780;
        if (stacked != null && stacked == shouldStack) {
            return;
        }
        stacked = shouldStack;
        BorderLayout layout = (BorderLayout) split.getLayout();
        split.remove(channelsCard);
        if (shouldStack) {
            layout.setHgap(0);
            layout.setVgap(14);
            channelsCard.setPreferredSize(new Dimension(0, 226));
            split.add(channelsCard, BorderLayout.NORTH);
            talkButton.setPreferredSize(new Dimension(168, 168));
        } else {
            layout.setHgap(16);
            layout.setVgap(0);
            channelsCard.setPreferredSize(new Dimension(272, 0));
            split.add(channelsCard, BorderLayout.WEST);
            talkButton.setPreferredSize(new Dimension(190, 190));
        }
        split.revalidate();
        split.repaint();
    }

    @Override
    public void refresh() {
        List<WalkieTalkieChannel> channels = DataManager.getInstance().getChannels();
        if (currentChannel != null) {
            currentChannel = channels.stream()
                    .filter(c -> c.getId().equals(currentChannel.getId()))
                    .findFirst()
                    .orElse(currentChannel);
        }
        channelList.removeAll();
        if (channels.isEmpty()) {
            channelList.add(UI.emptyState(Icon.Glyph.RADIO, "No channels yet",
                    "Create one and invite your circle."));
        } else {
            for (WalkieTalkieChannel channel : channels) {
                channelList.add(new ChannelRow(channel, channel.getId().equals(selectedId),
                        () -> joinChannel(channel)));
                channelList.add(UI.gap(6));
            }
        }
        channelList.revalidate();
        channelList.repaint();
    }

    private void joinChannel(WalkieTalkieChannel channel) {
        if (channel.isPrivate()) {
            String code = Dialogs.prompt(this, "Private channel",
                    "Enter the invite code for " + channel.getName() + ".", "", "Invite code");
            if (code == null) {
                return;
            }
            if (!code.trim().equalsIgnoreCase(channel.getInviteCode())) {
                Dialogs.alert(this, "Invalid code", "That invite code doesn't match this channel.");
                return;
            }
        }
        User me = DataManager.getInstance().getCurrentUser();
        if (me == null) {
            return;
        }
        currentChannel = channel;
        selectedId = channel.getId();
        Actions.joinVoiceChannel(me.getId(), channel.getId(), channel.getInviteCode());
        statusLabel.setForeground(Theme.GREEN);
        statusLabel.setText("Connected to " + channel.getName());
        channelLabel.setText(NetClient.get().isConnected()
                ? "Hold the button to talk. Everyone in the channel hears you."
                : "Hold the button to talk (offline preview).");
        talkButton.setEnabled(true);
        refresh();
    }

    private void createChannel() {
        String[] values = Dialogs.form(this, "New channel", "Live voice for your circle.",
                new String[] { "Channel name", "Invite code (optional)" },
                new String[] { "e.g. Study room", "Leave blank for a public channel" },
                new String[] { "", "" });
        if (values == null) {
            return;
        }
        String name = values[0].trim();
        if (name.isEmpty()) {
            Dialogs.alert(this, "Name required", "Give your channel a name to continue.");
            return;
        }
        String code = values[1].trim();
        boolean isPrivate = !code.isEmpty();
        if (isPrivate && code.length() < 3) {
            Dialogs.alert(this, "Code too short", "Use at least 3 characters for the invite code.");
            return;
        }
        WalkieTalkieChannel channel = DataManager.getInstance()
                .createChannel(name, isPrivate, code);
        Actions.createChannel(name, isPrivate, code);
        refresh();
        if (isPrivate) {
            Dialogs.alert(this, "Channel created",
                    "Share this invite code to let people in: " + channel.getInviteCode());
        }
    }

    /** A tappable channel row with lock and listener count. */
    private static final class ChannelRow extends JComponent {
        private final WalkieTalkieChannel channel;
        private final boolean selected;
        private final Runnable action;

        private ChannelRow(WalkieTalkieChannel channel, boolean selected, Runnable action) {
            this.channel = channel;
            this.selected = selected;
            this.action = action;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(230, 52));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Theme.quality(graphics);
            Shape pill = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
            if (selected) {
                g.setColor(Theme.ACCENT_SOFT);
                g.fill(pill);
            }
            Color ink = selected ? Theme.ACCENT : Theme.TEXT;
            Color sub = selected ? Theme.ACCENT : Theme.TEXT_TERTIARY;
            Icon.paint(g, channel.isPrivate() ? Icon.Glyph.LOCK : Icon.Glyph.RADIO, 12, 17, 18, ink, false);

            g.setFont(Theme.BODY_MEDIUM);
            g.setColor(ink);
            FontMetrics fm = g.getFontMetrics();
            String name = channel.getName();
            while (fm.stringWidth(name) > getWidth() - 92 && name.length() > 3) {
                name = name.substring(0, name.length() - 2);
            }
            g.drawString(name, 40, 23);

            g.setFont(Theme.FOOTNOTE);
            g.setColor(sub);
            String meta = channel.getActiveUserIds().size() + " listening";
            g.drawString(meta, 40, 39);

            if (selected) {
                g.setColor(Theme.ACCENT);
                g.fillOval(getWidth() - 22, 22, 7, 7);
            }
            g.dispose();
        }
    }

    /** Big circular hold-to-talk control. */
    private static final class TalkButton extends JComponent {
        private boolean pressed;
        private boolean hover;
        private Runnable onPress = () -> {
        };
        private Runnable onRelease = () -> {
        };

        private TalkButton() {
            setPreferredSize(new Dimension(190, 190));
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
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = true;
                        repaint();
                        onPress.run();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (pressed) {
                        pressed = false;
                        repaint();
                        onRelease.run();
                    }
                }
            });
        }

        private void onPress(Runnable action) {
            this.onPress = action;
        }

        private void onRelease(Runnable action) {
            this.onRelease = action;
        }

        @Override
        public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Theme.quality(graphics);
            int size = Math.min(getWidth(), getHeight()) - 8;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g.setColor(Theme.alpha(Theme.ACCENT, 26));
            g.fill(new Ellipse2D.Float(x - 2, y - 2, size + 4, size + 4));

            Color top;
            Color bottom;
            if (!isEnabled()) {
                top = Theme.HOVER;
                bottom = Theme.SEPARATOR_STRONG;
            } else if (pressed) {
                top = Theme.PINK;
                bottom = Theme.blend(Theme.PINK, Color.BLACK, 0.16f);
            } else if (hover) {
                top = Theme.blend(Theme.ACCENT, Color.WHITE, 0.14f);
                bottom = Theme.ACCENT;
            } else {
                top = Theme.blend(Theme.ACCENT, Color.WHITE, 0.08f);
                bottom = Theme.blend(Theme.ACCENT, Color.BLACK, 0.06f);
            }
            g.setPaint(new GradientPaint(x, y, top, x, y + size, bottom));
            g.fill(new Ellipse2D.Float(x, y, size, size));
            g.setColor(Theme.alpha(Color.WHITE, 46));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new Ellipse2D.Float(x + 0.5f, y + 0.5f, size - 1, size - 1));

            Color ink = isEnabled() ? Color.WHITE : Theme.TEXT_TERTIARY;
            int icon = Math.round(size * 0.26f);
            Icon.paint(g, Icon.Glyph.MIC, (getWidth() - icon) / 2, y + (int) (size * 0.24f), icon, ink, true);

            g.setFont(Theme.SMALL_MEDIUM);
            g.setColor(ink);
            FontMetrics fm = g.getFontMetrics();
            String label = pressed ? "LIVE" : "HOLD TO TALK";
            g.drawString(label, (getWidth() - fm.stringWidth(label)) / 2, y + (int) (size * 0.77f));
            g.dispose();
        }
    }

    /** Animated level meter shown under the talk button. */
    private static final class Waveform extends JComponent {
        private final int[] levels = new int[26];
        private final Random random = new Random();
        private final Timer timer;
        private boolean active;

        private Waveform() {
            setPreferredSize(new Dimension(0, 52));
            setOpaque(false);
            timer = new Timer(80, e -> {
                VoiceService voice = VoiceService.get();
                double level = voice.state() == VoiceService.State.TRANSMITTING
                        ? voice.level()
                        : (voice.isReceiving() ? 0.35 : 0);
                for (int i = 0; i < levels.length; i++) {
                    int base = level > 0 ? (int) (6 + level * 34 + random.nextInt(8)) : 4;
                    levels[i] = Math.max(4, base);
                }
                repaint();
                // Remote transmissions keep the meter alive; silence ends it.
                if (!active && !voice.isReceiving()) {
                    ((Timer) e.getSource()).stop();
                    for (int i = 0; i < levels.length; i++) {
                        levels[i] = 4;
                    }
                    repaint();
                }
            });
        }

        private void start() {
            active = true;
            timer.start();
        }

        private void stop() {
            timer.stop();
            active = false;
            for (int i = 0; i < levels.length; i++) {
                levels[i] = 4;
            }
            repaint();
        }

        /** Wakes the meter for incoming remote audio. */
        private void pulse() {
            if (!timer.isRunning()) {
                timer.start();
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Theme.quality(graphics);
            int count = levels.length;
            int gap = 5;
            int barWidth = Math.max(3, (getWidth() - gap * (count - 1)) / Math.max(1, count));
            int total = count * barWidth + gap * (count - 1);
            int startX = (getWidth() - total) / 2;
            int mid = getHeight() / 2;
            boolean live = active || timer.isRunning();
            for (int i = 0; i < count; i++) {
                int level = live ? levels[i] : 4;
                int h = Math.max(4, Math.min(getHeight() - 6, level));
                g.setColor(live ? Theme.ACCENT : Theme.SEPARATOR_STRONG);
                g.fillRoundRect(startX + i * (barWidth + gap), mid - h / 2, barWidth, h, barWidth, barWidth);
            }
            g.dispose();
        }
    }
}


package com.clyq.net;

import com.clyq.core.DataManager;
import com.clyq.core.Event;
import com.clyq.core.User;
import com.clyq.core.WalkieTalkieChannel;

import java.time.LocalDateTime;
import java.util.function.Supplier;

/**
 * End-to-end check of the hub round trip: start the server, connect a client,
 * sign in, then perform chat / events / walkie actions and confirm the
 * authoritative snapshot comes back through {@code SYNC}.
 *
 * Run:  java -cp bin com.clyq.net.HubSmokeTest
 */
public final class HubSmokeTest {
    private static int failures;

    public static void main(String[] args) throws Exception {
        int port = 5177;
        ClyqServer server = new ClyqServer(port);
        Thread serverThread = new Thread(() -> server.start(), "clyq-test-server");
        serverThread.setDaemon(true);
        serverThread.start();
        Thread.sleep(600); // let the socket bind

        DataManager data = DataManager.getInstance();
        NetClient net = NetClient.get();
        check("connect", net.connect("localhost", port));

        User aarav = Auth.login("aarav@bits-dubai.ac.ae", "pass123");
        check("login through hub", aarav != null);

        Actions.sendChatMessage(aarav.getId(), "Hello from the smoke test");
        check("chat round trip",
                eventually(() -> data.getMessages().stream()
                        .anyMatch(m -> "Hello from the smoke test".equals(m.getContent()))));

        Actions.createEvent(aarav.getId(), "Smoke Test Event", "round trip",
                LocalDateTime.now().plusDays(1), "Test Lab");
        check("event round trip",
                eventually(() -> data.getEvents().stream()
                        .anyMatch(e -> "Smoke Test Event".equals(e.getName()))));

        WalkieTalkieChannel channel = data.createChannel("Test Channel", false, "");
        check("channel round trip",
                eventually(() -> data.getChannels().stream()
                        .anyMatch(c -> "Test Channel".equals(c.getName()))));

        Actions.joinVoiceChannel(aarav.getId(), channel.getId(), "");
        check("presence round trip",
                eventually(() -> data.getChannels().stream()
                        .filter(c -> "Test Channel".equals(c.getName()))
                        .findFirst()
                        .map(c -> c.getActiveUserIds().contains(aarav.getId()))
                        .orElse(false)));

        Actions.toggleLike(data.getAllPosts().isEmpty() ? "" : data.getAllPosts().get(0).getId(), aarav.getId());

        net.disconnect();
        System.out.println(failures == 0
                ? "HubSmokeTest: ALL CHECKS PASSED"
                : "HubSmokeTest: " + failures + " CHECK(S) FAILED");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            failures++;
        }
    }

    /** Waits up to 4 s for a condition, polling while the hub round trip lands. */
    private static boolean eventually(Supplier<Boolean> condition) {
        long deadline = System.currentTimeMillis() + 4000;
        while (System.currentTimeMillis() < deadline) {
            if (Boolean.TRUE.equals(condition.get())) {
                return true;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return Boolean.TRUE.equals(condition.get());
    }
}
package com.clyq.net;

import com.clyq.core.DataManager;
import com.clyq.core.User;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Client-side link to the {@link ClyqServer}.
 *
 * Screens keep mutating {@link DataManager} exactly as offline; when this
 * client is connected, each action is also sent to the hub, which applies it
 * authoritatively and broadcasts a fresh snapshot back to everyone - so all
 * users' screens refresh within milliseconds.
 */
public final class NetClient {

    public interface ConnectionState {
        void onConnected();

        void onDisconnected(String reason);
    }

    private static final NetClient INSTANCE = new NetClient();

    public static NetClient get() {
        return INSTANCE;
    }

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private volatile boolean connected;
    private Thread reader;
    private String host;
    private int port;

    private final List<Consumer<String>> voiceListeners = new java.util.concurrent.CopyOnWriteArrayList<>();
    private volatile ConnectionState stateListener;

    private NetClient() {
    }

    // ------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------

    /** Connects to the hub; returns false quickly if unreachable. */
    public boolean connect(String host, int port) {
        if (connected) {
            return true;
        }
        this.host = host;
        this.port = port;
        try {
            socket = new Socket(host, port);
            socket.setTcpNoDelay(true);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            connected = true;
            reader = new Thread(this::readLoop, "clyq-net-reader");
            reader.setDaemon(true);
            reader.start();
            if (stateListener != null) {
                stateListener.onConnected();
            }
            System.out.println("[Clyq] Connected to hub " + host + ":" + port);
            return true;
        } catch (IOException e) {
            closeQuietly();
            return false;
        }
    }

    public void disconnect() {
        if (connected) {
            send(new Envelope(Envelope.Type.LOGOUT));
        }
        connected = false;
        closeQuietly();
    }

    public boolean isConnected() {
        return connected;
    }

    public String serverAddress() {
        return host + ":" + port;
    }

    public void setStateListener(ConnectionState listener) {
        this.stateListener = listener;
    }

    // ------------------------------------------------------------------
    // Auth
    // ------------------------------------------------------------------

    /** Authenticates against the hub; returns the user or null. */
    public User login(String email, String password) {
        PendingReply pending = beginReply();
        send(new Envelope(Envelope.Type.AUTH).field("email", email).field("password", password));
        return awaitAuth(pending);
    }

    /** Registers a new account on the hub; returns the user or null. */
    public User signup(User newUser) {
        PendingReply pending = beginReply();
        send(new Envelope(Envelope.Type.SIGNUP).payload(newUser));
        return awaitAuth(pending);
    }

    private PendingReply beginReply() {
        PendingReply pending = new PendingReply(new CountDownLatch(1), new AtomicReference<>());
        pendingReply = pending;
        return pending;
    }

    private User awaitAuth(PendingReply pending) {
        try {
            if (!pending.latch.await(6, TimeUnit.SECONDS)) {
                return null;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
        Envelope response = pending.slot.get();
        if (response == null || response.type() == Envelope.Type.AUTH_FAIL
                || response.type() == Envelope.Type.SIGNUP_FAIL) {
            return null;
        }
        DataManager.getInstance().applySnapshot(response.snapshot());
        User user = DataManager.getInstance().getUserById(response.field("userId"));
        DataManager.getInstance().setCurrentUser(user);
        return user;
    }

    private static final class PendingReply {
        final CountDownLatch latch;
        final AtomicReference<Envelope> slot;

        PendingReply(CountDownLatch latch, AtomicReference<Envelope> slot) {
            this.latch = latch;
            this.slot = slot;
        }
    }

    private volatile PendingReply pendingReply;

    // ------------------------------------------------------------------
    // Outbound actions (fire-and-forget; the snapshot comes back to us)
    // ------------------------------------------------------------------

    /** Sends a command if connected; silently ignored offline. */
    public void send(Envelope envelope) {
        if (!connected || out == null) {
            return;
        }
        synchronized (out) {
            try {
                out.writeObject(envelope);
                out.flush();
                out.reset();
            } catch (IOException e) {
                handleDisconnect(e);
            }
        }
    }

    // ------------------------------------------------------------------
    // Inbound
    // ------------------------------------------------------------------

    private void readLoop() {
        try {
            while (connected) {
                Envelope envelope = (Envelope) in.readObject();
                if (envelope == null) {
                    break;
                }
                handle(envelope);
            }
        } catch (Exception e) {
            if (connected) {
                handleDisconnect(e);
            }
        }
    }

    private void handle(Envelope envelope) {
        switch (envelope.type()) {
            case AUTH_OK, AUTH_FAIL, SIGNUP_OK, SIGNUP_FAIL -> {
                PendingReply pending = pendingReply;
                if (pending != null) {
                    pending.slot.set(envelope);
                    pending.latch.countDown();
                } else if (envelope.snapshot() != null) {
                    DataManager.getInstance().applySnapshot(envelope.snapshot());
                }
            }
            case SYNC -> DataManager.getInstance().applySnapshot(envelope.snapshot());
            case VOICE_RELAY -> VoiceService.get().play(envelope.data(),
                    parseInt(envelope.fieldOr("rate", "16000")));
            default -> {
            }
        }
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 16000;
        }
    }

    /** Subscribes to raw voice metadata (used by the level meter). */
    public void addVoiceListener(Consumer<String> listener) {
        voiceListeners.add(listener);
    }

    public void removeVoiceListener(Consumer<String> listener) {
        voiceListeners.remove(listener);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private void handleDisconnect(Exception cause) {
        if (!connected) {
            return;
        }
        connected = false;
        closeQuietly();
        String reason = cause == null ? "Connection lost" : cause.getMessage();
        System.out.println("[Clyq] Disconnected from hub: " + reason);
        ConnectionState listener = stateListener;
        if (listener != null) {
            listener.onDisconnected(reason == null ? "Connection lost" : reason);
        }
    }

    private void closeQuietly() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        socket = null;
        out = null;
        in = null;
    }
}
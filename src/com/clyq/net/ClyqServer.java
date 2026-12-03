package com.clyq.net;

import com.clyq.core.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The Clyq hub. Owns the authoritative {@link DataManager}, accepts client
 * connections, applies their commands and broadcasts a fresh {@link Snapshot}
 * to everyone after every change, so every user's screen updates instantly.
 *
 * Run:  java -cp bin com.clyq.net.ClyqServer [port]
 */
public class ClyqServer {

    /** One connected client: its socket, streams, identity and voice state. */
    private static final class Client extends Thread {
        private final ClyqServer server;
        private final Socket socket;
        private ObjectOutputStream out;
        private ObjectInputStream in;
        private String userId;
        private String voiceChannelId;

        private Client(ClyqServer server, Socket socket) {
            this.server = server;
            this.socket = socket;
            setDaemon(true);
            setName("clyq-client-" + socket.getPort());
        }

        @Override
        public void run() {
            try {
                out = new ObjectOutputStream(socket.getOutputStream());
                out.flush();
                in = new ObjectInputStream(socket.getInputStream());
                while (!socket.isClosed()) {
                    Envelope envelope = (Envelope) in.readObject();
                    if (envelope == null || envelope.type() == Envelope.Type.LOGOUT) {
                        break;
                    }
                    handle(envelope);
                }
            } catch (Exception e) {
                // Client dropped; fall through to cleanup.
            } finally {
                cleanup();
            }
        }

        private void handle(Envelope envelope) {
            DataManager data = DataManager.getInstance();
            switch (envelope.type()) {
                case AUTH -> {
                    User user = data.login(envelope.field("email"), envelope.field("password"));
                    if (user != null) {
                        this.userId = user.getId();
                        send(new Envelope(Envelope.Type.AUTH_OK)
                                .field("userId", user.getId())
                                .field("name", user.getName())
                                .snapshot(data.snapshot()));
                        System.out.println("[ClyqServer] " + user.getName() + " signed in ("
                                + server.clients.size() + " online)");
                    } else {
                        send(new Envelope(Envelope.Type.AUTH_FAIL));
                    }
                }
                case SIGNUP -> {
                    Object payload = envelope.payload();
                    if (payload instanceof User newUser) {
                        if (data.getUserById(newUser.getId()) != null
                                || data.getUsers().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(newUser.getEmail()))) {
                            send(new Envelope(Envelope.Type.SIGNUP_FAIL));
                        } else {
                            data.addUser(newUser);
                            data.setCurrentUser(newUser);
                            this.userId = newUser.getId();
                            send(new Envelope(Envelope.Type.SIGNUP_OK)
                                    .field("userId", newUser.getId())
                                    .snapshot(data.snapshot()));
                            server.syncAll();
                        }
                    }
                }
                case SEND_MESSAGE ->
                        data.sendMessage(envelope.field("userId"), envelope.field("content"));
                case ADD_POST -> {
                    Post post = new Post(DataManager.newId("P"), envelope.field("userId"),
                            envelope.field("content"));
                    data.addPost(post);
                }
                case DELETE_POST -> data.deletePost(envelope.field("postId"));
                case TOGGLE_LIKE -> data.toggleLike(envelope.field("postId"), envelope.field("userId"));
                case ADD_COMMENT -> data.commentOnPost(envelope.field("postId"),
                        new Comment(DataManager.newId("C"), envelope.field("postId"),
                                envelope.field("userId"), envelope.field("content")));
                case FOLLOW -> data.followUser(envelope.field("userId"), envelope.field("targetId"));
                case UNFOLLOW -> data.unfollowUser(envelope.field("userId"), envelope.field("targetId"));
                case ADD_EVENT -> data.createEvent(envelope.field("name"), envelope.field("description"),
                        LocalDateTime.parse(envelope.field("dateTime")), envelope.field("location"),
                        envelope.field("userId"));
                case CREATE_GROUP -> data.createGroup(envelope.field("name"), envelope.field("description"),
                        data.getUserById(envelope.field("userId")));
                case REQUEST_JOIN_GROUP -> data.requestJoinGroup(envelope.field("groupId"),
                        envelope.field("userId"));
                case APPROVE_REQUEST -> data.approveGroupRequest(envelope.field("requestId"));
                case REJECT_REQUEST -> data.rejectGroupRequest(envelope.field("requestId"));
                case ADD_COUNCIL -> data.addCouncilMember(envelope.field("groupId"), envelope.field("targetId"));
                case REMOVE_COUNCIL -> data.removeCouncilMember(envelope.field("groupId"), envelope.field("targetId"));
                case CREATE_CHANNEL -> data.createChannel(envelope.field("name"),
                        Boolean.parseBoolean(envelope.field("isPrivate")), envelope.fieldOr("inviteCode", ""));
                case JOIN_CHANNEL -> {
                    String channelId = envelope.field("channelId");
                    if (authorizeChannel(envelope.field("userId"), channelId, envelope.fieldOr("code", ""))) {
                        voiceChannelId = channelId;
                        data.joinVoiceChannel(channelId, envelope.field("userId"));
                    }
                }
                case LEAVE_CHANNEL -> {
                    voiceChannelId = null;
                    data.leaveVoiceChannel(envelope.field("channelId"), envelope.field("userId"));
                }
                case MARK_READ -> data.markNotificationRead(envelope.field("notificationId"));
                case MARK_ALL_READ -> data.markAllNotificationsRead(envelope.field("userId"));
                case UPDATE_BIO -> data.updateBio(envelope.field("userId"), envelope.field("bio"));
                case ADD_INTEREST -> data.addInterestFor(envelope.field("userId"), envelope.field("name"),
                        envelope.fieldOr("category", "Other"));
                case REMOVE_INTEREST -> data.removeInterestFor(envelope.field("userId"), envelope.field("name"));
                case VOICE -> server.relayVoice(this, envelope);
                case SYNC_REQUEST -> send(new Envelope(Envelope.Type.SYNC).snapshot(data.snapshot()));
                default -> {
                }
            }
        }

        private boolean authorizeChannel(String joinerId, String channelId, String code) {
            DataManager data = DataManager.getInstance();
            return data.getChannels().stream()
                    .filter(c -> c.getId().equals(channelId))
                    .findFirst()
                    .map(c -> !c.isPrivate() || code.equalsIgnoreCase(c.getInviteCode()))
                    .orElse(false);
        }

        private void send(Envelope envelope) {
            synchronized (this) {
                try {
                    out.writeObject(envelope);
                    out.flush();
                    out.reset();
                } catch (IOException e) {
                    // Connection is going away; the loop will clean up.
                }
            }
        }

        private void cleanup() {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            server.clients.remove(this);
            if (voiceChannelId != null && userId != null) {
                DataManager.getInstance().leaveVoiceChannel(voiceChannelId, userId);
            }
            if (userId != null) {
                User user = DataManager.getInstance().getUserById(userId);
                System.out.println("[ClyqServer] " + (user == null ? userId : user.getName())
                        + " disconnected (" + server.clients.size() + " online)");
            }
        }
    }

    private final CopyOnWriteArrayList<Client> clients = new CopyOnWriteArrayList<>();
    private final int port;

    public ClyqServer(int port) {
        this.port = port;
    }

    public void start() {
        DataManager data = DataManager.getInstance();
        DataSeeder.seed();
        // Every mutation performed on the hub is broadcast to all clients.
        data.addListener(category -> syncAll(), DataManager.Category.values());
        System.out.println("[ClyqServer] Clyq hub running on port " + port
                + " · " + data.getUsers().size() + " users, "
                + data.getMessages().size() + " messages loaded");
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket socket = serverSocket.accept();
                Client client = new Client(this, socket);
                clients.add(client);
                client.start();
            }
        } catch (IOException e) {
            System.err.println("[ClyqServer] Could not bind port " + port + ": " + e.getMessage());
        }
    }

    /** Applies are already done; push the fresh state to every client. */
    private void syncAll() {
        Envelope sync = new Envelope(Envelope.Type.SYNC).snapshot(DataManager.getInstance().snapshot());
        for (Client client : clients) {
            client.send(sync);
        }
    }

    /** Relays a live audio chunk to the other members of the channel. */
    private void relayVoice(Client sender, Envelope envelope) {
        if (sender.voiceChannelId == null) {
            return;
        }
        Envelope relay = new Envelope(Envelope.Type.VOICE_RELAY)
                .field("channelId", envelope.field("channelId"))
                .field("userId", envelope.fieldOr("userId", sender.userId))
                .field("rate", envelope.fieldOr("rate", "16000"))
                .data(envelope.data());
        for (Client client : clients) {
            if (client != sender && sender.voiceChannelId.equals(client.voiceChannelId)) {
                client.send(relay);
            }
        }
    }

    public static void main(String[] args) {
        int port = 5050;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
            }
        }
        new ClyqServer(port).start();
    }
}
package com.clyq.core;

import com.clyq.security.EncryptionUtil;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Single source of truth for all Clyq data.
 *
 * Runs in two modes:
 *  - Standalone: reads and writes the encrypted CSV store in {@code data/}.
 *  - Server-authoritative: the ClyqServer owns one instance; clients receive
 *    {@link Snapshot}s via {@link #applySnapshot(Snapshot)} and mirror it here.
 *
 * Mutations fire {@link DataListener} callbacks so the UI refreshes instantly,
 * and every mutation that produces a notification is centralised here so the
 * behaviour is identical on the server and offline.
 */
public class DataManager {
    private static DataManager instance;

    /** Data domains the UI can observe for live refresh. */
    public enum Category {
        USERS, POSTS, COMMENTS, MESSAGES, EVENTS, CHANNELS, GROUPS, REQUESTS, NOTIFICATIONS
    }

    /** Callback for live data changes. {@code category == null} means a full
     *  refresh (e.g. after applying a server snapshot). */
    public interface DataListener {
        void onDataChanged(Category category);
    }

    private static final class ListenerEntry {
        final DataListener listener;
        final Set<Category> categories;

        ListenerEntry(DataListener listener, Set<Category> categories) {
            this.listener = listener;
            this.categories = categories;
        }
    }

    private final List<ListenerEntry> listeners = new CopyOnWriteArrayList<>();
    private final Object lock = new Object();

    private List<User> users;
    private Map<String, Group> groups;
    private TreeSet<Event> events;
    private List<Message> messages;
    private List<WalkieTalkieChannel> channels;
    private List<Post> posts;
    private Map<String, List<Comment>> postComments;
    private List<Notification> notifications;
    private List<GroupRequest> groupRequests;
    private User currentUser;

    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.csv";
    private static final String GROUPS_FILE = DATA_DIR + "/groups.csv";
    private static final String EVENTS_FILE = DATA_DIR + "/events.csv";
    private static final String MESSAGES_FILE = DATA_DIR + "/messages.csv";
    private static final String CHANNELS_FILE = DATA_DIR + "/channels.csv";
    private static final String POSTS_FILE = DATA_DIR + "/posts.csv";
    private static final String COMMENTS_FILE = DATA_DIR + "/comments.csv";
    private static final String NOTIFICATIONS_FILE = DATA_DIR + "/notifications.csv";
    private static final String GROUP_REQUESTS_FILE = DATA_DIR + "/group_requests.csv";

    private DataManager() {
        users = new ArrayList<>();
        groups = new HashMap<>();
        events = new TreeSet<>();
        messages = new ArrayList<>();
        channels = new ArrayList<>();
        posts = new ArrayList<>();
        postComments = new HashMap<>();
        notifications = new ArrayList<>();
        groupRequests = new ArrayList<>();
        loadData();
    }

    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    // ------------------------------------------------------------------
    // Listener registration
    // ------------------------------------------------------------------

    /** Subscribes to every category. */
    public void addListener(DataListener listener) {
        addListener(listener, Category.values());
    }

    public void addListener(DataListener listener, Category... categories) {
        if (listener != null) {
            listeners.add(new ListenerEntry(listener, EnumSet.copyOf(Arrays.asList(categories))));
        }
    }

    public void removeListener(DataListener listener) {
        listeners.removeIf(entry -> entry.listener == listener);
    }

    private void fire(Category... categories) {
        for (ListenerEntry entry : listeners) {
            for (Category category : categories) {
                if (category == null || entry.categories.contains(category)) {
                    try {
                        entry.listener.onDataChanged(category);
                    } catch (RuntimeException ignored) {
                        // A broken listener must never break the data layer.
                    }
                }
            }
        }
    }

    /** Notifies every listener exactly once (used after a snapshot replace). */
    private void fireAll() {
        fire((Category) null);
    }

    // ------------------------------------------------------------------
    // Session
    // ------------------------------------------------------------------

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User login(String email, String password) {
        synchronized (lock) {
            for (User u : users) {
                if (u.getEmail().equalsIgnoreCase(email) && u.checkPassword(password)) {
                    currentUser = u;
                    return u;
                }
            }
            return null;
        }
    }

    // ------------------------------------------------------------------
    // Reads
    // ------------------------------------------------------------------

    public List<User> getUsers() {
        return users;
    }

    public Map<String, Group> getGroups() {
        return groups;
    }

    public TreeSet<Event> getEvents() {
        return events;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public List<WalkieTalkieChannel> getChannels() {
        return channels;
    }

    public List<Post> getPosts() {
        return posts;
    }

    public List<Notification> getNotifications() {
        return notifications;
    }

    public List<Notification> getNotificationsForUser(String userId) {
        synchronized (lock) {
            return notifications.stream()
                    .filter(n -> n.getUserId().equals(userId))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    public int getUnreadNotificationCount(String userId) {
        synchronized (lock) {
            return (int) notifications.stream()
                    .filter(n -> n.getUserId().equals(userId) && !n.isRead())
                    .count();
        }
    }

    public List<Comment> getCommentsForPost(String postId) {
        synchronized (lock) {
            return new ArrayList<>(postComments.getOrDefault(postId, new ArrayList<>()));
        }
    }

    public Post getPostById(String postId) {
        synchronized (lock) {
            return posts.stream()
                    .filter(p -> p.getId().equals(postId))
                    .findFirst()
                    .orElse(null);
        }
    }

    public List<Post> getPostsByUser(String userId) {
        synchronized (lock) {
            return posts.stream()
                    .filter(p -> p.getAuthorId().equals(userId))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    public List<Post> getFeedPosts(String userId) {
        synchronized (lock) {
            User user = getUserById(userId);
            if (user == null) {
                return new ArrayList<>();
            }
            return posts.stream()
                    .filter(p -> user.isFollowing(p.getAuthorId()) || p.getAuthorId().equals(userId))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    public List<Post> getAllPosts() {
        synchronized (lock) {
            return new ArrayList<>(posts);
        }
    }

    public User getUserById(String userId) {
        return users.stream()
                .filter(u -> u.getId().equals(userId))
                .findFirst()
                .orElse(null);
    }

    public List<GroupRequest> getPendingRequestsForGroup(String groupId) {
        synchronized (lock) {
            return groupRequests.stream()
                    .filter(r -> r.getGroupId().equals(groupId) && r.isPending())
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    public List<GroupRequest> getGroupRequestsForUser(String userId) {
        synchronized (lock) {
            return groupRequests.stream()
                    .filter(r -> r.getUserId().equals(userId))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    public List<User> getRecommendedPeers() {
        if (currentUser == null) {
            return new ArrayList<>();
        }
        return users.stream()
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .sorted((u1, u2) -> {
                    long match1 = u1.getInterests().stream().filter(currentUser.getInterests()::contains).count();
                    long match2 = u2.getInterests().stream().filter(currentUser.getInterests()::contains).count();
                    return Long.compare(match2, match1);
                })
                .limit(5)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------
    // Facade mutations (shared by the UI, the offline mode and the server)
    // ------------------------------------------------------------------

    public void addUser(User user) {
        synchronized (lock) {
            users.add(user);
            saveUsers();
        }
        fire(Category.USERS);
    }

    public void sendMessage(String senderId, String content) {
        addMessage(new Message(senderId, content));
    }

    public void addMessage(Message message) {
        synchronized (lock) {
            messages.add(message);
            saveMessages();
        }
        fire(Category.MESSAGES);
    }

    public void addPost(Post post) {
        synchronized (lock) {
            posts.add(0, post);
            savePosts();
        }
        fire(Category.POSTS);
    }

    public void deletePost(String postId) {
        synchronized (lock) {
            posts.removeIf(p -> p.getId().equals(postId));
            postComments.remove(postId);
            savePosts();
            saveComments();
        }
        fire(Category.POSTS, Category.COMMENTS);
    }

    /** Likes or unlikes on behalf of a user and notifies the author. */
    public void toggleLike(String postId, String userId) {
        Post post = getPostById(postId);
        if (post == null) {
            return;
        }
        boolean liking;
        List<Notification> created = new ArrayList<>();
        synchronized (lock) {
            liking = !post.isLikedBy(userId);
            if (liking) {
                post.addLike(userId);
                if (!post.getAuthorId().equals(userId)) {
                    User actor = getUserById(userId);
                    String actorName = actor == null ? "Someone" : actor.getName();
                    created.add(new Notification(newId("N"), post.getAuthorId(), "LIKE",
                            actorName + " liked your post", post.getId()));
                    notifications.addAll(0, created);
                    saveNotifications();
                }
            } else {
                post.removeLike(userId);
            }
            savePosts();
        }
        fire(liking ? new Category[] { Category.POSTS, Category.NOTIFICATIONS } : new Category[] { Category.POSTS });
    }

    /** Adds a comment and notifies the post author. */
    public void commentOnPost(String postId, Comment comment) {
        Post post = getPostById(postId);
        if (post == null) {
            return;
        }
        boolean notifyAuthor;
        synchronized (lock) {
            postComments.computeIfAbsent(postId, k -> new ArrayList<>()).add(comment);
            post.addComment(comment);
            savePosts();
            saveComments();
            notifyAuthor = !post.getAuthorId().equals(comment.getAuthorId());
            if (notifyAuthor) {
                User actor = getUserById(comment.getAuthorId());
                String actorName = actor == null ? "Someone" : actor.getName();
                Notification n = new Notification(newId("N"), post.getAuthorId(), "COMMENT",
                        actorName + " commented on your post", post.getId());
                notifications.add(0, n);
                saveNotifications();
            }
        }
        fire(notifyAuthor
                ? new Category[] { Category.POSTS, Category.COMMENTS, Category.NOTIFICATIONS }
                : new Category[] { Category.POSTS, Category.COMMENTS });
    }

    /** Back-compat path used by older code paths; no notification side effects. */
    public void addComment(String postId, Comment comment) {
        synchronized (lock) {
            postComments.computeIfAbsent(postId, k -> new ArrayList<>()).add(comment);
            Post post = getPostById(postId);
            if (post != null) {
                post.addComment(comment);
                savePosts();
            }
            saveComments();
        }
        fire(Category.POSTS, Category.COMMENTS);
    }

    public void addNotification(Notification notification) {
        synchronized (lock) {
            notifications.add(0, notification);
            saveNotifications();
        }
        fire(Category.NOTIFICATIONS);
    }

    public void markNotificationRead(String notificationId) {
        synchronized (lock) {
            notifications.stream()
                    .filter(n -> n.getId().equals(notificationId))
                    .findFirst()
                    .ifPresent(n -> n.setRead(true));
            saveNotifications();
        }
        fire(Category.NOTIFICATIONS);
    }

    public void markAllNotificationsRead(String userId) {
        synchronized (lock) {
            notifications.stream()
                    .filter(n -> n.getUserId().equals(userId) && !n.isRead())
                    .forEach(n -> n.setRead(true));
            saveNotifications();
        }
        fire(Category.NOTIFICATIONS);
    }

    public void followUser(String followerId, String followeeId) {
        boolean created = false;
        synchronized (lock) {
            User follower = getUserById(followerId);
            User followee = getUserById(followeeId);
            if (follower != null && followee != null && !followerId.equals(followeeId)
                    && !follower.isFollowing(followeeId)) {
                follower.follow(followeeId);
                followee.addFollower(followerId);
                saveUsers();
                Notification notif = new Notification(newId("N"), followeeId, "FOLLOW",
                        follower.getName() + " started following you", followerId);
                notifications.add(0, notif);
                saveNotifications();
                created = true;
            }
        }
        fire(created
                ? new Category[] { Category.USERS, Category.NOTIFICATIONS }
                : new Category[] { Category.USERS });
    }

    public void unfollowUser(String followerId, String followeeId) {
        synchronized (lock) {
            User follower = getUserById(followerId);
            User followee = getUserById(followeeId);
            if (follower != null && followee != null) {
                follower.unfollow(followeeId);
                followee.removeFollower(followerId);
                saveUsers();
            }
        }
        fire(Category.USERS);
    }

    public Event createEvent(String name, String description, LocalDateTime dateTime,
            String location, String organizerId) {
        Event event = new Event(newId("E"), name, description, dateTime, location, organizerId);
        synchronized (lock) {
            events.add(event);
            saveEvents();
        }
        fire(Category.EVENTS);
        return event;
    }

    public void addEvent(Event event) {
        synchronized (lock) {
            events.add(event);
            saveEvents();
        }
        fire(Category.EVENTS);
    }

    public Group createGroup(String name, String description, User creator) {
        Group group = new Group(newId("G"), name, description);
        if (creator != null) {
            group.addMember(creator.getId());
            if ("TEACHER".equalsIgnoreCase(creator.getUserType())) {
                group.setFacultyIncharge(creator.getId());
                group.addCouncilMember(creator.getId());
            }
        }
        synchronized (lock) {
            groups.put(group.getId(), group);
            saveGroups();
        }
        fire(Category.GROUPS);
        return group;
    }

    public void addGroup(Group group) {
        synchronized (lock) {
            groups.put(group.getId(), group);
            saveGroups();
        }
        fire(Category.GROUPS);
    }

    /** Sends a join request unless one is already pending. */
    public boolean requestJoinGroup(String groupId, String userId) {
        boolean added = false;
        synchronized (lock) {
            boolean already = groupRequests.stream()
                    .anyMatch(r -> r.getGroupId().equals(groupId) && r.getUserId().equals(userId) && r.isPending());
            if (!already) {
                groupRequests.add(new GroupRequest(newId("GR"), groupId, userId));
                saveGroupRequests();
                added = true;
            }
        }
        if (added) {
            fire(Category.REQUESTS);
        }
        return added;
    }

    public void addGroupRequest(GroupRequest request) {
        synchronized (lock) {
            groupRequests.add(request);
            saveGroupRequests();
        }
        fire(Category.REQUESTS);
    }

    public void approveGroupRequest(String requestId) {
        synchronized (lock) {
            groupRequests.stream()
                    .filter(r -> r.getId().equals(requestId) && r.isPending())
                    .findFirst()
                    .ifPresent(request -> {
                        request.approve();
                        Group group = groups.get(request.getGroupId());
                        if (group != null) {
                            group.addMember(request.getUserId());
                            saveGroups();
                        }
                        saveGroupRequests();
                    });
        }
        fire(Category.REQUESTS, Category.GROUPS);
    }

    public void rejectGroupRequest(String requestId) {
        synchronized (lock) {
            groupRequests.stream()
                    .filter(r -> r.getId().equals(requestId) && r.isPending())
                    .findFirst()
                    .ifPresent(request -> {
                        request.reject();
                        saveGroupRequests();
                    });
        }
        fire(Category.REQUESTS);
    }

    public void addCouncilMember(String groupId, String userId) {
        synchronized (lock) {
            Group group = groups.get(groupId);
            if (group != null) {
                group.addCouncilMember(userId);
                saveGroups();
            }
        }
        fire(Category.GROUPS);
    }

    public void removeCouncilMember(String groupId, String userId) {
        synchronized (lock) {
            Group group = groups.get(groupId);
            if (group != null) {
                group.removeCouncilMember(userId);
                saveGroups();
            }
        }
        fire(Category.GROUPS);
    }

    public WalkieTalkieChannel createChannel(String name, boolean isPrivate, String inviteCode) {
        WalkieTalkieChannel channel = new WalkieTalkieChannel(newId("WC"), name, isPrivate,
                isPrivate ? inviteCode.toUpperCase(Locale.ROOT) : "");
        synchronized (lock) {
            channels.add(channel);
            saveChannels();
        }
        fire(Category.CHANNELS);
        return channel;
    }

    public void addChannel(WalkieTalkieChannel channel) {
        synchronized (lock) {
            channels.add(channel);
            saveChannels();
        }
        fire(Category.CHANNELS);
    }

    /** Presence: joins a channel so listener counts and voice relay update live. */
    public void joinVoiceChannel(String channelId, String userId) {
        synchronized (lock) {
            channels.stream()
                    .filter(c -> c.getId().equals(channelId))
                    .findFirst()
                    .ifPresent(c -> c.join(userId));
            saveChannels();
        }
        fire(Category.CHANNELS);
    }

    public void leaveVoiceChannel(String channelId, String userId) {
        synchronized (lock) {
            channels.stream()
                    .filter(c -> c.getId().equals(channelId))
                    .findFirst()
                    .ifPresent(c -> c.leave(userId));
            saveChannels();
        }
        fire(Category.CHANNELS);
    }

    public void updateBio(String userId, String bio) {
        synchronized (lock) {
            User user = getUserById(userId);
            if (user != null) {
                user.setBio(bio);
                saveUsers();
            }
        }
        fire(Category.USERS);
    }

    public void addInterestFor(String userId, String name, String category) {
        synchronized (lock) {
            User user = getUserById(userId);
            if (user != null) {
                user.addInterest(new Interest(name, category));
                saveUsers();
            }
        }
        fire(Category.USERS);
    }

    public void removeInterestFor(String userId, String interestName) {
        synchronized (lock) {
            User user = getUserById(userId);
            if (user != null) {
                user.getInterests().removeIf(i -> i.getName().equalsIgnoreCase(interestName));
                saveUsers();
            }
        }
        fire(Category.USERS);
    }

    /** Stable, collision-resistant id generator for shared data. */
    public static String newId(String prefix) {
        return prefix + Long.toUnsignedString(System.currentTimeMillis(), 36)
                + Integer.toUnsignedString(new Random().nextInt(0x10000), 36);
    }

    // ------------------------------------------------------------------
    // Snapshot sync (server -> clients)
    // ------------------------------------------------------------------

    /** Captures the entire state for network transfer. */
    public Snapshot snapshot() {
        synchronized (lock) {
            Snapshot s = new Snapshot();
            s.users = new ArrayList<>(users);
            s.groups = new ArrayList<>(groups.values());
            s.events = new ArrayList<>(events);
            s.messages = new ArrayList<>(messages);
            s.channels = new ArrayList<>(channels);
            s.posts = new ArrayList<>(posts);
            Map<String, List<Comment>> comments = new HashMap<>();
            postComments.forEach((k, v) -> comments.put(k, new ArrayList<>(v)));
            s.comments = comments;
            s.notifications = new ArrayList<>(notifications);
            s.requests = new ArrayList<>(groupRequests);
            return s;
        }
    }

    /** Replaces local state with the server snapshot and notifies listeners. */
    public void applySnapshot(Snapshot s) {
        if (s == null) {
            return;
        }
        String currentUserId = currentUser == null ? null : currentUser.getId();
        synchronized (lock) {
            users = s.users == null ? new ArrayList<>() : new ArrayList<>(s.users);
            groups = new HashMap<>();
            if (s.groups != null) {
                for (Group g : s.groups) {
                    groups.put(g.getId(), g);
                }
            }
            events = new TreeSet<>();
            if (s.events != null) {
                events.addAll(s.events);
            }
            messages = s.messages == null ? new ArrayList<>() : new ArrayList<>(s.messages);
            channels = s.channels == null ? new ArrayList<>() : new ArrayList<>(s.channels);
            posts = s.posts == null ? new ArrayList<>() : new ArrayList<>(s.posts);
            postComments = s.comments == null ? new HashMap<>() : new HashMap<>(s.comments);
            notifications = s.notifications == null ? new ArrayList<>() : new ArrayList<>(s.notifications);
            groupRequests = s.requests == null ? new ArrayList<>() : new ArrayList<>(s.requests);

            if (currentUserId != null) {
                currentUser = getUserById(currentUserId);
            }
        }
        fireAll();
    }

    // ------------------------------------------------------------------
    // Persistence (encrypted CSV store)
    // ------------------------------------------------------------------

    private void loadData() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            if (Files.exists(Paths.get(USERS_FILE))) {
                for (String line : Files.readAllLines(Paths.get(USERS_FILE))) {
                    if (line.trim().isEmpty()) continue;
                    String decrypted = EncryptionUtil.decrypt(line);
                    if (decrypted != null) {
                        User u = UserFactory.fromCSV(decrypted);
                        if (u != null) users.add(u);
                    }
                }
            }
            if (Files.exists(Paths.get(GROUPS_FILE))) {
                for (String line : Files.readAllLines(Paths.get(GROUPS_FILE))) {
                    if (line.trim().isEmpty()) continue;
                    String decrypted = EncryptionUtil.decrypt(line);
                    if (decrypted != null) {
                        Group g = new Group("", "", "");
                        g.fromCSV(decrypted);
                        groups.put(g.getId(), g);
                    }
                }
            }
            if (Files.exists(Paths.get(EVENTS_FILE))) {
                for (String line : Files.readAllLines(Paths.get(EVENTS_FILE))) {
                    if (line.trim().isEmpty()) continue;
                    String decrypted = EncryptionUtil.decrypt(line);
                    if (decrypted != null) {
                        Event e = new Event("", "", "", LocalDateTime.now(), "", "");
                        e.fromCSV(decrypted);
                        events.add(e);
                    }
                }
            }
            if (Files.exists(Paths.get(MESSAGES_FILE))) {
                for (String line : Files.readAllLines(Paths.get(MESSAGES_FILE))) {
                    if (line.trim().isEmpty()) continue;
                    String decrypted = EncryptionUtil.decrypt(line);
                    if (decrypted != null) {
                        Message m = Message.parse(decrypted);
                        if (m != null) messages.add(m);
                    }
                }
            }
            if (Files.exists(Paths.get(CHANNELS_FILE))) {
                for (String line : Files.readAllLines(Paths.get(CHANNELS_FILE))) {
                    if (line.trim().isEmpty()) continue;
                    String decrypted = EncryptionUtil.decrypt(line);
                    if (decrypted != null) {
                        WalkieTalkieChannel c = new WalkieTalkieChannel("", "", false, "");
                        c.fromCSV(decrypted);
                        channels.add(c);
                    }
                }
            }
            if (Files.exists(Paths.get(POSTS_FILE))) {
                for (String line : Files.readAllLines(Paths.get(POSTS_FILE))) {
                    if (line.trim().isEmpty()) continue;
                    String decrypted = EncryptionUtil.decrypt(line);
                    if (decrypted != null) {
                        Post p = new Post("", "", "");
                        p.fromCSV(decrypted);
                        posts.add(p);
                    }
                }
            }
            if (Files.exists(Paths.get(COMMENTS_FILE))) {
                for (String line : Files.readAllLines(Paths.get(COMMENTS_FILE))) {
                    if (line.trim().isEmpty()) continue;
                    String decrypted = EncryptionUtil.decrypt(line);
                    if (decrypted != null) {
                        Comment c = new Comment("", "", "", "");
                        c.fromCSV(decrypted);
                        postComments.computeIfAbsent(c.getPostId(), k -> new ArrayList<>()).add(c);
                        Post post = getPostById(c.getPostId());
                        if (post != null) {
                            post.addComment(c);
                        }
                    }
                }
            }
            if (Files.exists(Paths.get(NOTIFICATIONS_FILE))) {
                for (String line : Files.readAllLines(Paths.get(NOTIFICATIONS_FILE))) {
                    if (line.trim().isEmpty()) continue;
                    String decrypted = EncryptionUtil.decrypt(line);
                    if (decrypted != null) {
                        Notification n = new Notification("", "", "", "", "");
                        n.fromCSV(decrypted);
                        notifications.add(n);
                    }
                }
            }
            if (Files.exists(Paths.get(GROUP_REQUESTS_FILE))) {
                for (String line : Files.readAllLines(Paths.get(GROUP_REQUESTS_FILE))) {
                    if (line.trim().isEmpty()) continue;
                    String decrypted = EncryptionUtil.decrypt(line);
                    if (decrypted != null) {
                        GroupRequest gr = new GroupRequest("", "", "");
                        gr.fromCSV(decrypted);
                        groupRequests.add(gr);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveUsers() {
        writeLines(USERS_FILE, users, User::toCSV);
    }

    public void saveGroups() {
        writeLines(GROUPS_FILE, groups.values(), Group::toCSV);
    }

    public void saveEvents() {
        writeLines(EVENTS_FILE, events, Event::toCSV);
    }

    public void saveMessages() {
        writeLines(MESSAGES_FILE, messages, Message::toCSV);
    }

    public void saveChannels() {
        writeLines(CHANNELS_FILE, channels, WalkieTalkieChannel::toCSV);
    }

    public void savePosts() {
        writeLines(POSTS_FILE, posts, Post::toCSV);
    }

    public void saveComments() {
        synchronized (lock) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(COMMENTS_FILE))) {
                for (List<Comment> comments : postComments.values()) {
                    for (Comment c : comments) {
                        writer.println(EncryptionUtil.encrypt(c.toCSV()));
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void saveNotifications() {
        writeLines(NOTIFICATIONS_FILE, notifications, Notification::toCSV);
    }

    public void saveGroupRequests() {
        writeLines(GROUP_REQUESTS_FILE, groupRequests, GroupRequest::toCSV);
    }

    private <T> void writeLines(String file, Collection<T> items, java.util.function.Function<T, String> csv) {
        synchronized (lock) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                for (T item : items) {
                    writer.println(EncryptionUtil.encrypt(csv.apply(item)));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
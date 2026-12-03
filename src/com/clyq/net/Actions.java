package com.clyq.net;

import com.clyq.core.DataManager;

import java.time.LocalDateTime;

/**
 * Every user action the screens can perform. Each action mutates the local
 * {@link DataManager} (so the UI reacts instantly and offline mode works) and,
 * when the {@link NetClient} is connected, the same command is sent to the
 * hub, which applies it authoritatively and broadcasts the fresh state back
 * to everyone.
 */
public final class Actions {
    private Actions() {
    }

    private static DataManager data() {
        return DataManager.getInstance();
    }

    private static void forward(Envelope envelope) {
        NetClient.get().send(envelope);
    }

    private static String me() {
        return data().getCurrentUser() == null ? "" : data().getCurrentUser().getId();
    }

    // ---- Chat ----

    public static void sendChatMessage(String senderId, String content) {
        data().sendMessage(senderId, content);
        forward(new Envelope(Envelope.Type.SEND_MESSAGE)
                .field("userId", senderId).field("content", content));
    }

    // ---- Feed ----

    public static void createPost(String authorId, String content) {
        data().addPost(new com.clyq.core.Post(DataManager.newId("P"), authorId, content));
        forward(new Envelope(Envelope.Type.ADD_POST)
                .field("userId", authorId).field("content", content));
    }

    public static void deletePost(String postId) {
        data().deletePost(postId);
        forward(new Envelope(Envelope.Type.DELETE_POST).field("postId", postId));
    }

    public static void toggleLike(String postId, String userId) {
        data().toggleLike(postId, userId);
        forward(new Envelope(Envelope.Type.TOGGLE_LIKE)
                .field("postId", postId).field("userId", userId));
    }

    public static void commentOnPost(String postId, String userId, String content) {
        data().commentOnPost(postId, new com.clyq.core.Comment(
                DataManager.newId("C"), postId, userId, content));
        forward(new Envelope(Envelope.Type.ADD_COMMENT)
                .field("postId", postId).field("userId", userId).field("content", content));
    }

    // ---- People ----

    public static void follow(String userId, String targetId) {
        data().followUser(userId, targetId);
        forward(new Envelope(Envelope.Type.FOLLOW)
                .field("userId", userId).field("targetId", targetId));
    }

    public static void unfollow(String userId, String targetId) {
        data().unfollowUser(userId, targetId);
        forward(new Envelope(Envelope.Type.UNFOLLOW)
                .field("userId", userId).field("targetId", targetId));
    }

    // ---- Events ----

    public static void createEvent(String organizerId, String name, String description,
            LocalDateTime dateTime, String location) {
        data().createEvent(name, description, dateTime, location, organizerId);
        forward(new Envelope(Envelope.Type.ADD_EVENT)
                .field("userId", organizerId).field("name", name)
                .field("description", description)
                .field("dateTime", dateTime.toString())
                .field("location", location));
    }

    // ---- Groups ----

    public static void createGroup(String userId, String name, String description) {
        data().createGroup(name, description, data().getUserById(userId));
        forward(new Envelope(Envelope.Type.CREATE_GROUP)
                .field("userId", userId).field("name", name).field("description", description));
    }

    public static boolean requestJoinGroup(String userId, String groupId) {
        boolean added = data().requestJoinGroup(groupId, userId);
        if (added) {
            forward(new Envelope(Envelope.Type.REQUEST_JOIN_GROUP)
                    .field("userId", userId).field("groupId", groupId));
        }
        return added;
    }

    public static void approveRequest(String requestId) {
        data().approveGroupRequest(requestId);
        forward(new Envelope(Envelope.Type.APPROVE_REQUEST).field("requestId", requestId));
    }

    public static void rejectRequest(String requestId) {
        data().rejectGroupRequest(requestId);
        forward(new Envelope(Envelope.Type.REJECT_REQUEST).field("requestId", requestId));
    }

    public static void addCouncilMember(String groupId, String targetId) {
        data().addCouncilMember(groupId, targetId);
        forward(new Envelope(Envelope.Type.ADD_COUNCIL)
                .field("groupId", groupId).field("targetId", targetId));
    }

    public static void removeCouncilMember(String groupId, String targetId) {
        data().removeCouncilMember(groupId, targetId);
        forward(new Envelope(Envelope.Type.REMOVE_COUNCIL)
                .field("groupId", groupId).field("targetId", targetId));
    }

    // ---- Walkie ----

    public static void createChannel(String name, boolean isPrivate, String inviteCode) {
        data().createChannel(name, isPrivate, inviteCode);
        forward(new Envelope(Envelope.Type.CREATE_CHANNEL)
                .field("name", name).field("isPrivate", String.valueOf(isPrivate))
                .field("inviteCode", inviteCode));
    }

    public static void joinVoiceChannel(String userId, String channelId, String inviteCode) {
        data().joinVoiceChannel(channelId, userId);
        forward(new Envelope(Envelope.Type.JOIN_CHANNEL)
                .field("userId", userId).field("channelId", channelId)
                .field("code", inviteCode == null ? "" : inviteCode));
    }

    public static void leaveVoiceChannel(String userId, String channelId) {
        data().leaveVoiceChannel(channelId, userId);
        forward(new Envelope(Envelope.Type.LEAVE_CHANNEL)
                .field("userId", userId).field("channelId", channelId));
    }

    // ---- Notifications ----

    public static void markRead(String notificationId) {
        data().markNotificationRead(notificationId);
        forward(new Envelope(Envelope.Type.MARK_READ).field("notificationId", notificationId));
    }

    public static void markAllRead(String userId) {
        data().markAllNotificationsRead(userId);
        forward(new Envelope(Envelope.Type.MARK_ALL_READ).field("userId", userId));
    }

    // ---- Profile ----

    public static void updateBio(String userId, String bio) {
        data().updateBio(userId, bio);
        forward(new Envelope(Envelope.Type.UPDATE_BIO)
                .field("userId", userId).field("bio", bio));
    }

    public static void addInterest(String userId, String name, String category) {
        data().addInterestFor(userId, name, category);
        forward(new Envelope(Envelope.Type.ADD_INTEREST)
                .field("userId", userId).field("name", name).field("category", category));
    }

    public static void removeInterest(String userId, String interestName) {
        data().removeInterestFor(userId, interestName);
        forward(new Envelope(Envelope.Type.REMOVE_INTEREST)
                .field("userId", userId).field("name", interestName));
    }
}
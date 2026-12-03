package com.clyq.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A complete, serializable view of all shared data. The server builds one
 * after every mutation and broadcasts it; clients apply it via
 * {@link DataManager#applySnapshot(Snapshot)}.
 */
public class Snapshot implements Serializable {
    private static final long serialVersionUID = 1L;

    public List<User> users = new ArrayList<>();
    public List<Group> groups = new ArrayList<>();
    public List<Event> events = new ArrayList<>();
    public List<Message> messages = new ArrayList<>();
    public List<WalkieTalkieChannel> channels = new ArrayList<>();
    public List<Post> posts = new ArrayList<>();
    public Map<String, List<Comment>> comments = new HashMap<>();
    public List<Notification> notifications = new ArrayList<>();
    public List<GroupRequest> requests = new ArrayList<>();
}
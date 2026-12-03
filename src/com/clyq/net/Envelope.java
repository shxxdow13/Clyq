package com.clyq.net;

import com.clyq.core.Snapshot;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * The single wire format between the Clyq server and its clients.
 *
 * An envelope is either:
 *  - a command  (client -> server, identified by {@link Type} with fields),
 *  - a reply    (server -> client, e.g. AUTH_OK carrying a snapshot), or
 *  - a broadcast(server -> all clients, e.g. SYNC or a relayed voice chunk).
 */
public class Envelope implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Every message type spoken on the wire. */
    public enum Type {
        // Client -> server
        AUTH, SIGNUP, SYNC_REQUEST,
        SEND_MESSAGE, ADD_POST, DELETE_POST, TOGGLE_LIKE, ADD_COMMENT,
        FOLLOW, UNFOLLOW, ADD_EVENT, CREATE_GROUP, REQUEST_JOIN_GROUP,
        APPROVE_REQUEST, REJECT_REQUEST, ADD_COUNCIL, REMOVE_COUNCIL,
        CREATE_CHANNEL, JOIN_CHANNEL, LEAVE_CHANNEL, MARK_READ, MARK_ALL_READ,
        UPDATE_BIO, ADD_INTEREST, REMOVE_INTEREST,
        VOICE, LOGOUT,

        // Server -> client
        AUTH_OK, AUTH_FAIL, SIGNUP_OK, SIGNUP_FAIL, SYNC, VOICE_RELAY, PONG
    }

    private Type type;
    private Map<String, String> fields = new HashMap<>();
    private byte[] data;
    private Object payload;
    private Snapshot snapshot;

    public Envelope(Type type) {
        this.type = type;
    }

    public static Envelope of(Type type, String key, String value) {
        Envelope e = new Envelope(type);
        e.fields.put(key, value);
        return e;
    }

    public Type type() {
        return type;
    }

    public Envelope field(String key, String value) {
        fields.put(key, value);
        return this;
    }

    public String field(String key) {
        return fields.get(key);
    }

    public String fieldOr(String key, String fallback) {
        String v = fields.get(key);
        return v == null ? fallback : v;
    }

    public byte[] data() {
        return data;
    }

    public Envelope data(byte[] data) {
        this.data = data;
        return this;
    }

    public Object payload() {
        return payload;
    }

    public Envelope payload(Object payload) {
        this.payload = payload;
        return this;
    }

    public Snapshot snapshot() {
        return snapshot;
    }

    public Envelope snapshot(Snapshot snapshot) {
        this.snapshot = snapshot;
        return this;
    }
}
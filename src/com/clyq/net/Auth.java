package com.clyq.net;

import com.clyq.core.DataManager;
import com.clyq.core.User;

/**
 * Authentication facade: validates against the hub when connected and against
 * the local encrypted store otherwise. Screens call this instead of touching
 * the network or {@link DataManager#login} directly.
 */
public final class Auth {
    private Auth() {
    }

    public static User login(String email, String password) {
        NetClient net = NetClient.get();
        if (net.isConnected()) {
            return net.login(email, password);
        }
        return DataManager.getInstance().login(email, password);
    }

    public static User signup(User newUser) {
        NetClient net = NetClient.get();
        if (net.isConnected()) {
            return net.signup(newUser);
        }
        DataManager data = DataManager.getInstance();
        data.addUser(newUser);
        data.setCurrentUser(newUser);
        return newUser;
    }
}
package com.clyq.interfaces;

import com.clyq.core.User;

public interface Connectable {
    void connect(User user);
    void disconnect(User user);
}

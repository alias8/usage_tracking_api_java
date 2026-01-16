package org.example.strategy;

import org.example.model.User;

public interface RateLimitStrategy {

    boolean isAllowed(User user);

    void recordRequest(User user);
}

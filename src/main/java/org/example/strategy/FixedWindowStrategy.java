package org.example.strategy;

import org.example.model.User;
import org.example.repository.UserRepository;

import java.time.Duration;
import java.time.Instant;

public class FixedWindowStrategy implements RateLimitStrategy {

    private static final Duration RATE_LIMIT_WINDOW = Duration.ofHours(1);
    private final UserRepository userRepository;

    public FixedWindowStrategy(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean isAllowed(User user) {
        resetWindowIfExpired(user);
        return user.getCurrentApiCalls() < user.getPlan().getApiCallsLimitPerHour();
    }

    @Override
    public void recordRequest(User user) {
        resetWindowIfExpired(user);
        user.setCurrentApiCalls(user.getCurrentApiCalls() + 1);
        userRepository.save(user);
    }

    private void resetWindowIfExpired(User user) {
        Instant now = Instant.now();
        Instant windowStart = user.getRateLimitWindowStart();

        if (windowStart == null || Duration.between(windowStart, now).compareTo(RATE_LIMIT_WINDOW) >= 0) {
            user.setRateLimitWindowStart(now);
            user.setCurrentApiCalls(0);
            userRepository.save(user);
        }
    }
}

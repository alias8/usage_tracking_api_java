package org.example.service;

import org.example.model.User;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class FixedWindowRateLimiter {

    private static final Duration RATE_LIMIT_WINDOW = Duration.ofHours(1);
    private UserRepository userRepository;

    public void resetWindowIfExpired(User user) {
        Instant now = Instant.now();
        Instant windowStart = user.getRateLimitWindowStart();

        if (windowStart == null || Duration.between(windowStart, now).compareTo(RATE_LIMIT_WINDOW) >= 0) {
            user.setRateLimitWindowStart(now);
            user.setCurrentApiCalls(0);
            userRepository.save(user);
        }
    }

}

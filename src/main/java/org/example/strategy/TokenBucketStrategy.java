package org.example.strategy;

import org.example.model.User;
import org.example.repository.UserRepository;

import java.time.Duration;
import java.time.Instant;

public class TokenBucketStrategy implements RateLimitStrategy {

    private final UserRepository userRepository;

    public TokenBucketStrategy(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean isAllowed(User user) {
        refillTokens(user);
        return user.getAvailableTokens() >= 1.0;
    }

    @Override
    public void recordRequest(User user) {
        refillTokens(user);
        user.setAvailableTokens(user.getAvailableTokens() - 1.0);
        userRepository.save(user);
    }

    private void refillTokens(User user) {
        Instant now = Instant.now();
        int bucketCapacity = user.getPlan().getApiCallsLimitPerHour();

        // Initialize bucket if this is the first request
        if (user.getAvailableTokens() == null || user.getLastTokenRefillTime() == null) {
            user.setAvailableTokens((double) bucketCapacity);
            user.setLastTokenRefillTime(now);
            userRepository.save(user);
            return;
        }

        // Calculate tokens to add based on elapsed time
        Duration elapsed = Duration.between(user.getLastTokenRefillTime(), now);
        double tokensPerSecond = bucketCapacity / 3600.0;
        double tokensToAdd = elapsed.toMillis() / 1000.0 * tokensPerSecond;

        if (tokensToAdd > 0) {
            double newTokens = Math.min(bucketCapacity, user.getAvailableTokens() + tokensToAdd);
            user.setAvailableTokens(newTokens);
            user.setLastTokenRefillTime(now);
            userRepository.save(user);
        }
    }
}

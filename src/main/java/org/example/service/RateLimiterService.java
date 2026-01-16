package org.example.service;

import org.example.model.User;
import org.example.repository.ApiCallLogRepository;
import org.example.repository.UserRepository;
import org.example.strategy.FixedWindowStrategy;
import org.example.strategy.RateLimitStrategy;
import org.example.strategy.SlidingWindowLogStrategy;
import org.example.strategy.TokenBucketStrategy;
import org.springframework.stereotype.Service;

@Service
public class RateLimiterService {

    private final RateLimitStrategy strategy;

    public RateLimiterService(UserRepository userRepository, ApiCallLogRepository apiCallLogRepository) {
        // Default: Token bucket strategy (allows bursts, most popular approach)
        // Alternatives:
        //   new SlidingWindowLogStrategy(apiCallLogRepository) - precise, no bursts
        //   new FixedWindowStrategy(userRepository) - simple, less accurate
        this.strategy = new TokenBucketStrategy(userRepository);
    }

    public boolean isAllowed(User user) {
        return strategy.isAllowed(user);
    }

    public void recordRequest(User user) {
        strategy.recordRequest(user);
    }
}

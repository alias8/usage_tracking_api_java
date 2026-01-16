package org.example.service;

import org.example.model.User;
import org.example.repository.ApiCallLogRepository;
import org.example.repository.UserRepository;
import org.example.strategy.FixedWindowStrategy;
import org.example.strategy.RateLimitStrategy;
import org.example.strategy.SlidingWindowLogStrategy;
import org.springframework.stereotype.Service;

@Service
public class RateLimiterService {

    private final RateLimitStrategy strategy;

    public RateLimiterService(UserRepository userRepository, ApiCallLogRepository apiCallLogRepository) {
        // Hardcoded to use sliding window log strategy
        // To switch back to fixed window: new FixedWindowStrategy(userRepository)
        this.strategy = new SlidingWindowLogStrategy(apiCallLogRepository);
    }

    public boolean isAllowed(User user) {
        return strategy.isAllowed(user);
    }

    public void recordRequest(User user) {
        strategy.recordRequest(user);
    }
}

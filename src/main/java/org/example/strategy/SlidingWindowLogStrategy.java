package org.example.strategy;

import org.example.model.ApiCallLog;
import org.example.model.User;
import org.example.repository.ApiCallLogRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

public class SlidingWindowLogStrategy implements RateLimitStrategy {

    private static final Duration RATE_LIMIT_WINDOW = Duration.ofHours(1);
    private final ApiCallLogRepository apiCallLogRepository;

    public SlidingWindowLogStrategy(ApiCallLogRepository apiCallLogRepository) {
        this.apiCallLogRepository = apiCallLogRepository;
    }

    @Override
    public boolean isAllowed(User user) {
        Instant windowStart = Instant.now().minus(RATE_LIMIT_WINDOW);
        long requestCount = apiCallLogRepository.countByUserAndTimestampAfter(user, windowStart);
        return requestCount < user.getPlan().getApiCallsLimitPerHour();
    }

    @Override
    @Transactional
    public void recordRequest(User user) {
        Instant now = Instant.now();

        // Record the new request
        ApiCallLog log = new ApiCallLog(user, now);
        apiCallLogRepository.save(log);

        // Clean up old entries outside the window to prevent unbounded growth
        Instant windowStart = now.minus(RATE_LIMIT_WINDOW);
        apiCallLogRepository.deleteByUserAndTimestampBefore(user, windowStart);
    }
}

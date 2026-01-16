package org.example.strategy;

import org.example.model.Plan;
import org.example.model.User;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenBucketStrategyTest {

    @Mock
    private UserRepository userRepository;

    private TokenBucketStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new TokenBucketStrategy(userRepository);
    }

    @Test
    void isAllowed_hasTokens_returnsTrue() {
        User user = createUser(100);
        user.setAvailableTokens(50.0);
        user.setLastTokenRefillTime(Instant.now());

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
    }

    @Test
    void isAllowed_exactlyOneToken_returnsTrue() {
        User user = createUser(100);
        user.setAvailableTokens(1.0);
        user.setLastTokenRefillTime(Instant.now());

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
    }

    @Test
    void isAllowed_lessThanOneToken_returnsFalse() {
        User user = createUser(100);
        user.setAvailableTokens(0.5);
        user.setLastTokenRefillTime(Instant.now());

        boolean result = strategy.isAllowed(user);

        assertFalse(result);
    }

    @Test
    void isAllowed_zeroTokens_returnsFalse() {
        User user = createUser(100);
        user.setAvailableTokens(0.0);
        user.setLastTokenRefillTime(Instant.now());

        boolean result = strategy.isAllowed(user);

        assertFalse(result);
    }

    @Test
    void isAllowed_firstRequest_initializesBucket() {
        User user = createUser(100);
        user.setAvailableTokens(null);
        user.setLastTokenRefillTime(null);

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
        assertEquals(100.0, user.getAvailableTokens());
        assertNotNull(user.getLastTokenRefillTime());
        verify(userRepository).save(user);
    }

    @Test
    void isAllowed_refillsTokensAfterTime() {
        User user = createUser(3600); // 1 token per second
        user.setAvailableTokens(0.0);
        user.setLastTokenRefillTime(Instant.now().minus(10, ChronoUnit.SECONDS));

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
        assertTrue(user.getAvailableTokens() >= 9.0); // Allow some tolerance
        assertTrue(user.getAvailableTokens() <= 11.0);
    }

    @Test
    void isAllowed_doesNotExceedBucketCapacity() {
        User user = createUser(100);
        user.setAvailableTokens(95.0);
        user.setLastTokenRefillTime(Instant.now().minus(1, ChronoUnit.HOURS));

        strategy.isAllowed(user);

        assertEquals(100.0, user.getAvailableTokens());
    }

    @Test
    void recordRequest_consumesOneToken() {
        User user = createUser(100);
        user.setAvailableTokens(50.0);
        user.setLastTokenRefillTime(Instant.now());

        strategy.recordRequest(user);

        assertEquals(49.0, user.getAvailableTokens());
        verify(userRepository).save(user);
    }

    @Test
    void recordRequest_firstRequest_initializesAndConsumes() {
        User user = createUser(100);
        user.setAvailableTokens(null);
        user.setLastTokenRefillTime(null);

        strategy.recordRequest(user);

        assertEquals(99.0, user.getAvailableTokens());
        verify(userRepository, times(2)).save(user);
    }

    @Test
    void recordRequest_refillsThenConsumes() {
        User user = createUser(3600); // 1 token per second
        user.setAvailableTokens(5.0);
        user.setLastTokenRefillTime(Instant.now().minus(10, ChronoUnit.SECONDS));

        strategy.recordRequest(user);

        // Should have ~15 tokens after refill, then consume 1
        assertTrue(user.getAvailableTokens() >= 13.0);
        assertTrue(user.getAvailableTokens() <= 15.0);
    }

    @Test
    void isAllowed_partialTokenRefill() {
        User user = createUser(360); // 0.1 tokens per second
        user.setAvailableTokens(0.0);
        user.setLastTokenRefillTime(Instant.now().minus(5, ChronoUnit.SECONDS));

        boolean result = strategy.isAllowed(user);

        // Should have ~0.5 tokens, not enough
        assertFalse(result);
        assertTrue(user.getAvailableTokens() >= 0.4);
        assertTrue(user.getAvailableTokens() <= 0.6);
    }

    @Test
    void recordRequest_canGoBelowZero() {
        User user = createUser(100);
        user.setAvailableTokens(0.5);
        user.setLastTokenRefillTime(Instant.now());

        strategy.recordRequest(user);

        assertEquals(-0.5, user.getAvailableTokens());
    }

    @Test
    void isAllowed_noRefillNeededWhenJustUpdated() {
        User user = createUser(100);
        user.setAvailableTokens(50.0);
        Instant recentTime = Instant.now();
        user.setLastTokenRefillTime(recentTime);

        strategy.isAllowed(user);

        // Tokens should remain approximately the same (may add tiny amount due to timing)
        assertTrue(user.getAvailableTokens() >= 49.9);
        assertTrue(user.getAvailableTokens() <= 50.1);
    }

    @Test
    void tokenRefillRate_calculatedCorrectly() {
        // With limit of 100 per hour, rate is 100/3600 ≈ 0.0278 tokens/second
        User user = createUser(100);
        user.setAvailableTokens(0.0);
        user.setLastTokenRefillTime(Instant.now().minus(36, ChronoUnit.SECONDS));

        strategy.isAllowed(user);

        // Should have ~1 token after 36 seconds (100/3600 * 36 = 1)
        assertTrue(user.getAvailableTokens() >= 0.9);
        assertTrue(user.getAvailableTokens() <= 1.1);
    }

    private User createUser(int limit) {
        Plan plan = new Plan();
        plan.setApiCallsLimitPerHour(limit);

        User user = new User();
        user.setPlan(plan);

        return user;
    }
}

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
class FixedWindowStrategyTest {

    @Mock
    private UserRepository userRepository;

    private FixedWindowStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new FixedWindowStrategy(userRepository);
    }

    @Test
    void isAllowed_underLimit_returnsTrue() {
        User user = createUser(5, 100);
        user.setRateLimitWindowStart(Instant.now());

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
    }

    @Test
    void isAllowed_atLimit_returnsFalse() {
        User user = createUser(100, 100);
        user.setRateLimitWindowStart(Instant.now());

        boolean result = strategy.isAllowed(user);

        assertFalse(result);
    }

    @Test
    void isAllowed_overLimit_returnsFalse() {
        User user = createUser(150, 100);
        user.setRateLimitWindowStart(Instant.now());

        boolean result = strategy.isAllowed(user);

        assertFalse(result);
    }

    @Test
    void isAllowed_windowExpired_resetsCounterAndReturnsTrue() {
        User user = createUser(100, 100);
        user.setRateLimitWindowStart(Instant.now().minus(2, ChronoUnit.HOURS));

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
        assertEquals(0, user.getCurrentApiCalls());
        verify(userRepository).save(user);
    }

    @Test
    void isAllowed_nullWindowStart_initializesWindow() {
        User user = createUser(0, 100);
        user.setRateLimitWindowStart(null);

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
        assertNotNull(user.getRateLimitWindowStart());
        verify(userRepository).save(user);
    }

    @Test
    void recordRequest_incrementsCounter() {
        User user = createUser(5, 100);
        user.setRateLimitWindowStart(Instant.now());

        strategy.recordRequest(user);

        assertEquals(6, user.getCurrentApiCalls());
        verify(userRepository).save(user);
    }

    @Test
    void recordRequest_windowExpired_resetsAndRecordsRequest() {
        User user = createUser(100, 100);
        user.setRateLimitWindowStart(Instant.now().minus(2, ChronoUnit.HOURS));

        strategy.recordRequest(user);

        assertEquals(1, user.getCurrentApiCalls());
        verify(userRepository, times(2)).save(user);
    }

    @Test
    void isAllowed_windowJustExpired_resetsCounter() {
        User user = createUser(100, 100);
        user.setRateLimitWindowStart(Instant.now().minus(60, ChronoUnit.MINUTES));

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
        assertEquals(0, user.getCurrentApiCalls());
    }

    @Test
    void isAllowed_windowNotYetExpired_doesNotResetCounter() {
        User user = createUser(50, 100);
        user.setRateLimitWindowStart(Instant.now().minus(59, ChronoUnit.MINUTES));

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
        assertEquals(50, user.getCurrentApiCalls());
        verify(userRepository, never()).save(user);
    }

    private User createUser(int currentCalls, int limit) {
        Plan plan = new Plan();
        plan.setApiCallsLimitPerHour(limit);

        User user = new User();
        user.setCurrentApiCalls(currentCalls);
        user.setPlan(plan);

        return user;
    }
}

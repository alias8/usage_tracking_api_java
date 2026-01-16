package org.example.strategy;

import org.example.model.ApiCallLog;
import org.example.model.Plan;
import org.example.model.User;
import org.example.repository.ApiCallLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SlidingWindowLogStrategyTest {

    @Mock
    private ApiCallLogRepository apiCallLogRepository;

    private SlidingWindowLogStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new SlidingWindowLogStrategy(apiCallLogRepository);
    }

    @Test
    void isAllowed_underLimit_returnsTrue() {
        User user = createUser(100);
        when(apiCallLogRepository.countByUserAndTimestampAfter(eq(user), any(Instant.class)))
                .thenReturn(50L);

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
    }

    @Test
    void isAllowed_atLimit_returnsFalse() {
        User user = createUser(100);
        when(apiCallLogRepository.countByUserAndTimestampAfter(eq(user), any(Instant.class)))
                .thenReturn(100L);

        boolean result = strategy.isAllowed(user);

        assertFalse(result);
    }

    @Test
    void isAllowed_overLimit_returnsFalse() {
        User user = createUser(100);
        when(apiCallLogRepository.countByUserAndTimestampAfter(eq(user), any(Instant.class)))
                .thenReturn(150L);

        boolean result = strategy.isAllowed(user);

        assertFalse(result);
    }

    @Test
    void isAllowed_noRequests_returnsTrue() {
        User user = createUser(100);
        when(apiCallLogRepository.countByUserAndTimestampAfter(eq(user), any(Instant.class)))
                .thenReturn(0L);

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
    }

    @Test
    void isAllowed_queriesWithCorrectWindowStart() {
        User user = createUser(100);
        Instant beforeCall = Instant.now().minus(1, ChronoUnit.HOURS);

        when(apiCallLogRepository.countByUserAndTimestampAfter(eq(user), any(Instant.class)))
                .thenReturn(0L);

        strategy.isAllowed(user);

        ArgumentCaptor<Instant> instantCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(apiCallLogRepository).countByUserAndTimestampAfter(eq(user), instantCaptor.capture());

        Instant capturedWindowStart = instantCaptor.getValue();
        assertTrue(capturedWindowStart.isAfter(beforeCall.minus(1, ChronoUnit.SECONDS)));
        assertTrue(capturedWindowStart.isBefore(Instant.now().minus(59, ChronoUnit.MINUTES)));
    }

    @Test
    void recordRequest_savesNewLogEntry() {
        User user = createUser(100);

        strategy.recordRequest(user);

        ArgumentCaptor<ApiCallLog> logCaptor = ArgumentCaptor.forClass(ApiCallLog.class);
        verify(apiCallLogRepository).save(logCaptor.capture());

        ApiCallLog savedLog = logCaptor.getValue();
        assertEquals(user, savedLog.getUser());
        assertNotNull(savedLog.getTimestamp());
    }

    @Test
    void recordRequest_deletesOldEntries() {
        User user = createUser(100);

        strategy.recordRequest(user);

        verify(apiCallLogRepository).deleteByUserAndTimestampBefore(eq(user), any(Instant.class));
    }

    @Test
    void recordRequest_deletesEntriesOutsideWindow() {
        User user = createUser(100);
        Instant beforeCall = Instant.now();

        strategy.recordRequest(user);

        ArgumentCaptor<Instant> instantCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(apiCallLogRepository).deleteByUserAndTimestampBefore(eq(user), instantCaptor.capture());

        Instant deleteThreshold = instantCaptor.getValue();
        assertTrue(deleteThreshold.isAfter(beforeCall.minus(61, ChronoUnit.MINUTES)));
        assertTrue(deleteThreshold.isBefore(beforeCall.minus(59, ChronoUnit.MINUTES)));
    }

    @Test
    void isAllowed_oneUnderLimit_returnsTrue() {
        User user = createUser(100);
        when(apiCallLogRepository.countByUserAndTimestampAfter(eq(user), any(Instant.class)))
                .thenReturn(99L);

        boolean result = strategy.isAllowed(user);

        assertTrue(result);
    }

    private User createUser(int limit) {
        Plan plan = new Plan();
        plan.setApiCallsLimitPerHour(limit);

        User user = new User();
        user.setPlan(plan);

        return user;
    }
}

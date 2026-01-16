package org.example.controller;

import org.example.model.Plan;
import org.example.model.User;
import org.example.repository.UserRepository;
import org.example.service.FixedWindowRateLimiter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckUsageControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private FixedWindowRateLimiter fixedWindowRateLimiter;

    private CheckUsageController controller;

    @BeforeEach
    void setUp() {
        controller = new CheckUsageController(userRepository, fixedWindowRateLimiter);
    }

    @Test
    void canRequestApi_userNotFound_returnsFalse() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findByUserId(userId)).thenReturn(Optional.empty());

        boolean result = controller.canRequestApi(userId);

        assertFalse(result);
        verify(userRepository).findByUserId(userId);
        verifyNoInteractions(fixedWindowRateLimiter);
    }

    @Test
    void canRequestApi_userUnderLimit_returnsTrue() {
        UUID userId = UUID.randomUUID();
        User user = createUserWithApiCalls(5, 100);
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(user));

        boolean result = controller.canRequestApi(userId);

        assertTrue(result);
        verify(fixedWindowRateLimiter).resetWindowIfExpired(user);
    }

    @Test
    void canRequestApi_userAtLimit_returnsFalse() {
        UUID userId = UUID.randomUUID();
        User user = createUserWithApiCalls(100, 100);
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(user));

        boolean result = controller.canRequestApi(userId);

        assertFalse(result);
        verify(fixedWindowRateLimiter).resetWindowIfExpired(user);
    }

    @Test
    void canRequestApi_userOverLimit_returnsFalse() {
        UUID userId = UUID.randomUUID();
        User user = createUserWithApiCalls(150, 100);
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(user));

        boolean result = controller.canRequestApi(userId);

        assertFalse(result);
        verify(fixedWindowRateLimiter).resetWindowIfExpired(user);
    }

    @Test
    void canRequestApi_userAtZeroCalls_returnsTrue() {
        UUID userId = UUID.randomUUID();
        User user = createUserWithApiCalls(0, 100);
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(user));

        boolean result = controller.canRequestApi(userId);

        assertTrue(result);
        verify(fixedWindowRateLimiter).resetWindowIfExpired(user);
    }

    private User createUserWithApiCalls(int currentCalls, int limit) {
        Plan plan = new Plan();
        plan.setApiCallsLimitPerHour(limit);

        User user = new User();
        user.setCurrentApiCalls(currentCalls);
        user.setPlan(plan);

        return user;
    }
}

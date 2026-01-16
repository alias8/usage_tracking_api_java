package org.example.controller;

import org.example.model.User;
import org.example.repository.UserRepository;
import org.example.service.FixedWindowRateLimiter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

@RestController
public class CheckUsageController {

    private final UserRepository userRepository;
    private final FixedWindowRateLimiter fixedWindowRateLimiter;

    public CheckUsageController(UserRepository userRepository, FixedWindowRateLimiter fixedWindowRateLimiter) {
        this.userRepository = userRepository;
        this.fixedWindowRateLimiter = fixedWindowRateLimiter;
    }

    // When this endpoint is called, the user id is looked up in the database and we see if the user can do 1 more API call.
    @GetMapping("/can_request_api/{userId}")
    public boolean canRequestApi(@PathVariable UUID userId) {
        Optional<User> userOptional = userRepository.findByUserId(userId);

        if (userOptional.isEmpty()) {
            return false;
        }

        User user = userOptional.get();
        fixedWindowRateLimiter.resetWindowIfExpired(user);
        return user.getCurrentApiCalls() < user.getPlan().getApiCallsLimitPerHour();
    }

    @PostMapping("/record_api_call/{userId}")
    public boolean recordApiCall(@PathVariable UUID userId) {
        Optional<User> userOptional = userRepository.findByUserId(userId);

        if (userOptional.isEmpty()) {
            return false;
        }

        User user = userOptional.get();
        fixedWindowRateLimiter.resetWindowIfExpired(user);

        if (user.getCurrentApiCalls() >= user.getPlan().getApiCallsLimitPerHour()) {
            return false;
        }

        user.setCurrentApiCalls(user.getCurrentApiCalls() + 1);
        userRepository.save(user);
        return true;
    }


}

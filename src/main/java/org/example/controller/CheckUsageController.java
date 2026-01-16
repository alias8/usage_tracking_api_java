package org.example.controller;

import org.example.model.User;
import org.example.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

@RestController
public class CheckUsageController {

    private final UserRepository userRepository;

    public CheckUsageController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // When this endpoint is called, the user id is looked up in the database and we see if the user can do 1 more API call.
    @GetMapping("/can_request_api/{userId}")
    public boolean canRequestApi(@PathVariable UUID userId) {
        Optional<User> userOptional = userRepository.findByUserId(userId);

        if (userOptional.isEmpty()) {
            return false;
        }

        User user = userOptional.get();
        return user.getCurrentApiCalls() < user.getPlan().getApiCallsLimitPerHour();
    }
}

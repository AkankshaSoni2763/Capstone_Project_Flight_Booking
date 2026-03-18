package com.wipro.flightbooking.USER_MS_R.service.impl;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.wipro.flightbooking.USER_MS_R.dto.LoginRequest;
import com.wipro.flightbooking.USER_MS_R.dto.LoginResponse;
import com.wipro.flightbooking.USER_MS_R.entity.User;
import com.wipro.flightbooking.USER_MS_R.repository.UserReadRepo;
import com.wipro.flightbooking.USER_MS_R.service.UserReadService;

@Service
public class UserReadServiceImpl implements UserReadService {

    private static final Logger logger = LoggerFactory.getLogger(UserReadServiceImpl.class);

    @Autowired
    private UserReadRepo userReadRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Kafka: auto sync when user registers in USER-MS-W
    @KafkaListener(topics = "user-registered", groupId = "user-read-group")
    public void consumeUserRegistered(String message) {
        logger.info("Kafka received: {}", message);
        String[] parts = message.split(",");

        User user = new User();
        user.setId(Long.parseLong(parts[0]));
        user.setName(parts[1]);
        user.setEmail(parts[2]);
        user.setPassword(parts[3]);

        userReadRepo.save(user);
        logger.info("User synced to read DB: {}", parts[2]);
    }

    @Override
    public LoginResponse loginUser(LoginRequest request) {
        Optional<User> userOpt = userReadRepo.findByEmail(request.getEmail());
        LoginResponse response = new LoginResponse();

        if (userOpt.isPresent() &&
                passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
            User user = userOpt.get();
            response.setId(user.getId());
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setMessage("Login successful.");
        } else {
            response.setMessage("Invalid email or password.");
        }
        return response;
    }

    @Override
    public User findById(Long id) {
        return userReadRepo.findById(id).orElse(null);
    }

    @Override
    public List<User> findAll() {
        return userReadRepo.findAll();
    }
}
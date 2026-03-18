package com.wipro.flightbooking.USER_MS_W.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.wipro.flightbooking.USER_MS_W.dto.SignUpRequest;
import com.wipro.flightbooking.USER_MS_W.entity.User;
import com.wipro.flightbooking.USER_MS_W.repository.UserRepo;
import com.wipro.flightbooking.USER_MS_W.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

  
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public String registerUser(SignUpRequest request) {
        logger.info("Registering user: {}", request.getEmail());

//        if user exits prevent duplicates
        if (userRepo.findByEmail(request.getEmail()).isPresent()) {
            return "Email is already registered.";
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
//        scramble the password using bcrypt
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User saved = userRepo.save(user);
        logger.info("User registered: {}", saved.getEmail());

      
        String message = saved.getId() + "," + saved.getName() + ","
                + saved.getEmail() + "," + saved.getPassword();
//       publish message to kafka and user-ms-r consume it
        kafkaTemplate.send("user-registered", message);
        logger.info("User published to Kafka: {}", saved.getEmail());

        return "Registration successful.";
    }
}
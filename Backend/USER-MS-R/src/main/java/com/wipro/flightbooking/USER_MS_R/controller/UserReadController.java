package com.wipro.flightbooking.USER_MS_R.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.wipro.flightbooking.USER_MS_R.dto.LoginRequest;
import com.wipro.flightbooking.USER_MS_R.dto.LoginResponse;
import com.wipro.flightbooking.USER_MS_R.entity.User;
import com.wipro.flightbooking.USER_MS_R.service.UserReadService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/user-r")
@Tag(name = "User Read Controller", description = "CQRS Read Side - Login and fetch users")
public class UserReadController {

    private static final Logger logger = LoggerFactory.getLogger(UserReadController.class);

    @Autowired
    private UserReadService userReadService;

    @Operation(summary = "User Login")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        logger.info("Login attempt: {}", request.getEmail());
        LoginResponse response = userReadService.loginUser(request);
        if (response.getMessage().contains("successful")) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @Operation(summary = "Get User by ID")
    @GetMapping("/{id}")
    public ResponseEntity<User> findById(@PathVariable Long id) {
        User user = userReadService.findById(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @Operation(summary = "Get All Users")
    @GetMapping
    public ResponseEntity<List<User>> findAll() {
        List<User> list = userReadService.findAll();
        if (list != null && !list.isEmpty()) {
            return ResponseEntity.ok(list);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
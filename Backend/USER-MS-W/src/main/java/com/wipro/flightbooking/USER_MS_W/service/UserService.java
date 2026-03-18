package com.wipro.flightbooking.USER_MS_W.service;

import com.wipro.flightbooking.USER_MS_W.dto.SignUpRequest;

public interface UserService {
    String registerUser(SignUpRequest request);
}
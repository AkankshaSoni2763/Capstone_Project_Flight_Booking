package com.wipro.flightbooking.USER_MS_R.service;

import java.util.List;
import com.wipro.flightbooking.USER_MS_R.dto.LoginRequest;
import com.wipro.flightbooking.USER_MS_R.dto.LoginResponse;
import com.wipro.flightbooking.USER_MS_R.entity.User;

public interface UserReadService {
    LoginResponse loginUser(LoginRequest request);
    User findById(Long id);
    List<User> findAll();
}
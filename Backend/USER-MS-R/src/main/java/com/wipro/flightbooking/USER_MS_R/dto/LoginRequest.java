package com.wipro.flightbooking.USER_MS_R.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}
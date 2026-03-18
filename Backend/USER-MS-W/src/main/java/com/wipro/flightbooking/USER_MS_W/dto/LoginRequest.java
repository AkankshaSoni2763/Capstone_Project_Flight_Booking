package com.wipro.flightbooking.USER_MS_W.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;

    public LoginRequest() {
    }
}
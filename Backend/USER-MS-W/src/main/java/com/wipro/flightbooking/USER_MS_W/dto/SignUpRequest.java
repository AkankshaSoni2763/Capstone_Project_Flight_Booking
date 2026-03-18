package com.wipro.flightbooking.USER_MS_W.dto;

import lombok.Data;

@Data
public class SignUpRequest {
    private String name;
    private String email;
    private String password;
}
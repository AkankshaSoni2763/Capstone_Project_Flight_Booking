package com.wipro.flightbooking.USER_MS_W.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private Long id;
    private String name;
    private String email;
    private String message; 
}
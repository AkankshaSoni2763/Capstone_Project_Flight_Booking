package com.wipro.payment_ms.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private Long bookingId;
    private Long userId;
    private Double amount;
    private String paymentMode;
    private String cardNumber;
    private String cardExpiry;
    
    private String upiId;   
}
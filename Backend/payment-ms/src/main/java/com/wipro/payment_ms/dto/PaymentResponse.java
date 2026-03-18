package com.wipro.payment_ms.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PaymentResponse {
    private Long paymentId;
    private Long bookingId;
    private Long userId;
    private Double amount;
    private String paymentMode;
    private String paymentStatus;
    private String message;
    private LocalDateTime paidAt;
}
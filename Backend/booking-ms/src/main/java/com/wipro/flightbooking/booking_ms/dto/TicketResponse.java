package com.wipro.flightbooking.booking_ms.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TicketResponse {
    private Long ticketId;
    private String ticketNumber;
    private Long bookingId;
    private Long userId;
    private String flightNumber;
    private String source;
    private String destination;
    private LocalDate travelDate;
    private Double amount;
    private String paymentStatus;
    private LocalDateTime generatedAt;
}
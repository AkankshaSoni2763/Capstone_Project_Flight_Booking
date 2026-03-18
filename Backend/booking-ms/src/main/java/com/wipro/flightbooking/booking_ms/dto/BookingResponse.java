package com.wipro.flightbooking.booking_ms.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BookingResponse {
    private Long bookingId;
    private Long userId;
    private Long flightId;
    private String flightNumber;
    private String source;
    private String destination;
    private LocalDate travelDate;
    private Double amount;
    private String status;
    private LocalDateTime bookedAt;
}
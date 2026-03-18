package com.wipro.flightbooking.booking_ms.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class BookingRequest {
    private Long userId;
    private Long flightId;
    private String flightNumber;
    private String source;
    private String destination;
    private LocalDate travelDate;
    private Double amount;
}
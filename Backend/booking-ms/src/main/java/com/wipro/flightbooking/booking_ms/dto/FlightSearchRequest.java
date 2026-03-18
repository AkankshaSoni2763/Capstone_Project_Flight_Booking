package com.wipro.flightbooking.booking_ms.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class FlightSearchRequest {
    private String source;
    private String destination;
    private LocalDate travelDate;
}
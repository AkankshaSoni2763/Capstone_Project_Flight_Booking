package com.wipro.flightbooking.booking_ms.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class FlightSearchResponse {
    private Long flightId;
    private String flightNumber;
    private String aircraftName;
    private String source;
    private String destination;
    private LocalDate travelDate;
    private int availableSeats;
    private Double finalPrice;
    private String departureTime;
    private String arrivalTime;
    private String airlineLogo;
}
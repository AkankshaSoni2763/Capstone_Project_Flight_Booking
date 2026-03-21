package com.wipro.flightbooking.flight_ms.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "flights")
@Data
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "flight_number")
    private String flightNumber;

    @Column(name = "aircraft_name")
    private String aircraftName;

    @Column(name = "source")
    private String source;

    @Column(name = "destination")
    private String destination;

    @Column(name = "from_date")
    private LocalDate fromDate;

    @Column(name = "to_date")
    private LocalDate toDate;

    @Column(name = "base_price")
    private Double basePrice;

    @Column(name = "total_seats")
    private int totalSeats;

    @Column(name = "booked_seats")
    private int bookedSeats;
    
    
    @Column(name = "departure_time")
    private String departureTime;

    @Column(name = "arrival_time")  
    private String arrivalTime;
    
    @Column(name = "airline_logo")
    private String airlineLogo;
}
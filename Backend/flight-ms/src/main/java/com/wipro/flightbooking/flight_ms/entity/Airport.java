package com.wipro.flightbooking.flight_ms.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "airports")
@Data 
public class Airport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "airport_code", unique = true, length = 10)
    private String code; 

    @Column(name = "city_name")
    private String city;

    @Column(name = "airport_name")
    private String name; 
}
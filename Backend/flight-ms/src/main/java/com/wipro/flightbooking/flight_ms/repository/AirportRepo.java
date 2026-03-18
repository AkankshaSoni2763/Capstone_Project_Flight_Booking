package com.wipro.flightbooking.flight_ms.repository;

import com.wipro.flightbooking.flight_ms.entity.Airport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AirportRepo extends JpaRepository<Airport, Long> {
    
   
    List<Airport> findByCityContainingIgnoreCaseOrCodeContainingIgnoreCase(String city, String code);
}
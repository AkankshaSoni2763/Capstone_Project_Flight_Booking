package com.wipro.flightbooking.flight_ms.service;

import com.wipro.flightbooking.flight_ms.dto.FlightSearchRequest;
import com.wipro.flightbooking.flight_ms.dto.FlightSearchResponse;
import com.wipro.flightbooking.flight_ms.entity.Airport;
import com.wipro.flightbooking.flight_ms.entity.Flight;
import java.util.List;

public interface FlightService {
    List<FlightSearchResponse> searchFlights(FlightSearchRequest request);
    Flight addFlight(Flight flight);
    List<Flight> getAllFlights();
    List<Airport> searchAirports(String keyword);
}
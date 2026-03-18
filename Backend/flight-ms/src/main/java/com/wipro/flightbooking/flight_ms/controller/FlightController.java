package com.wipro.flightbooking.flight_ms.controller;

import com.wipro.flightbooking.flight_ms.dto.FlightSearchRequest;
import com.wipro.flightbooking.flight_ms.dto.FlightSearchResponse;
import com.wipro.flightbooking.flight_ms.entity.Airport; // FIX: Added import
import com.wipro.flightbooking.flight_ms.entity.Flight;
import com.wipro.flightbooking.flight_ms.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
@Tag(name = "Flight Controller", description = "Flight search and management APIs")
public class FlightController {

    private static final Logger logger = LoggerFactory.getLogger(FlightController.class);

    @Autowired
    private FlightService flightService;

//    airport
    @Operation(summary = "Search airports by city or airport code (min 3 chars)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of matching airports"),
        @ApiResponse(responseCode = "400", description = "Invalid search keyword supplied")
    })
    @GetMapping("/airports/search")
    public ResponseEntity<List<Airport>> searchAirports(@RequestParam String keyword) {
        logger.info("Searching airports with keyword: {}", keyword);
        List<Airport> airports = flightService.searchAirports(keyword);
        return ResponseEntity.ok(airports);
    }

//   flight
    @Operation(summary = "Search flights by source, destination and travel date")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Flights found"),
        @ApiResponse(responseCode = "404", description = "No flights found matching the criteria")
    })
    @PostMapping("/search")
    public ResponseEntity<List<FlightSearchResponse>> searchFlights(@RequestBody FlightSearchRequest request) {
        logger.info("Search request received for Source: {} to Destination: {}", request.getSource(), request.getDestination());
        List<FlightSearchResponse> results = flightService.searchFlights(request);
        
        if (results.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(results);
        }
        return ResponseEntity.ok(results);
    }

//  add flight
    @Operation(summary = "Add a new flight")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Flight added successfully")
    })
    @PostMapping("/add")
    public ResponseEntity<Flight> addFlight(@RequestBody Flight flight) {
        logger.info("Adding flight: {}", flight.getFlightNumber());
        Flight saved = flightService.addFlight(flight);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

//   get flight
    @Operation(summary = "Get all flights")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "All flights retrieved")
    })
    @GetMapping
    public ResponseEntity<List<Flight>> getAllFlights() {
        return ResponseEntity.ok(flightService.getAllFlights());
    }
}
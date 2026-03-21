package com.wipro.flightbooking.booking_ms.controller;

import com.wipro.flightbooking.booking_ms.dto.*;
import com.wipro.flightbooking.booking_ms.service.BookingService;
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
import java.util.HashMap;
import java.util.Map;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")

@Tag(name = "Booking Controller", description = "Flight search and booking management")
public class BookingController {

    private static final Logger logger = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;

    @Operation(summary = "Search available flights")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Flights found"),
        @ApiResponse(responseCode = "404", description = "No flights found")
    })
  
    
    @PostMapping("/search")
    public ResponseEntity<?> searchFlights(@RequestBody FlightSearchRequest request) {
        logger.info("Search request received at Booking MS");
        List<FlightSearchResponse> results = bookingService.searchFlights(request);
        
        if (results.isEmpty()) {
            // This shows when FLIGHT-MS is down OR no flights found
            Map<String, String> response = new HashMap<>();
            response.put("message", "Flight service is currently unavailable. Please try again later.");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        }
        return ResponseEntity.ok(results);
    }
    
    
    @Operation(summary = "Initiate a booking")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Booking initiated"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping("/initiate")
    public ResponseEntity<BookingResponse> initiateBooking(
            @RequestBody BookingRequest request) {
        logger.info("Booking initiate for user: {}", request.getUserId());
        BookingResponse response = bookingService.initiateBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get booking by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Booking found"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingById(
            @PathVariable Long bookingId) {
        logger.info("Fetching booking: {}", bookingId);
        BookingResponse response = bookingService.getBookingById(bookingId);
        if (response != null) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @Operation(summary = "Get all bookings by user ID")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BookingResponse>> getBookingsByUserId(
            @PathVariable Long userId) {
        logger.info("Fetching bookings for user: {}", userId);
        List<BookingResponse> bookings = bookingService.getBookingsByUserId(userId);
        if (bookings.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(bookings);
    }

    @Operation(summary = "Update booking status")
    @PutMapping("/{bookingId}/status")
    public ResponseEntity<BookingResponse> updateStatus(
            @PathVariable Long bookingId,
            @RequestParam String status) {
        logger.info("Updating booking {} to {}", bookingId, status);
        BookingResponse response = bookingService.updateBookingStatus(bookingId, status);
        if (response != null) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @Operation(summary = "Get ticket by booking ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ticket found"),
        @ApiResponse(responseCode = "404", description = "Ticket not found")
    })
    @GetMapping("/{bookingId}/ticket")
    public ResponseEntity<TicketResponse> getTicket(
            @PathVariable Long bookingId) {
        logger.info("Fetching ticket for booking: {}", bookingId);
        TicketResponse response = bookingService.getTicketByBookingId(bookingId);
        if (response != null) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
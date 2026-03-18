package com.wipro.flightbooking.booking_ms.service;

import com.wipro.flightbooking.booking_ms.dto.BookingRequest;
import com.wipro.flightbooking.booking_ms.dto.BookingResponse;
import com.wipro.flightbooking.booking_ms.dto.FlightSearchRequest;
import com.wipro.flightbooking.booking_ms.dto.FlightSearchResponse;
import com.wipro.flightbooking.booking_ms.dto.TicketResponse;
import java.util.List;

public interface BookingService {
    List<FlightSearchResponse> searchFlights(FlightSearchRequest request);
    BookingResponse initiateBooking(BookingRequest request);
    BookingResponse getBookingById(Long bookingId);
    List<BookingResponse> getBookingsByUserId(Long userId);
    BookingResponse updateBookingStatus(Long bookingId, String status);
    TicketResponse getTicketByBookingId(Long bookingId);
}
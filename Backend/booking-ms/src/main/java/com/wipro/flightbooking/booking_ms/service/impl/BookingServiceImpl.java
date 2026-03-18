package com.wipro.flightbooking.booking_ms.service.impl;

import com.wipro.flightbooking.booking_ms.dto.*;
import com.wipro.flightbooking.booking_ms.entity.Booking;
import com.wipro.flightbooking.booking_ms.entity.Ticket;
import com.wipro.flightbooking.booking_ms.repository.BookingRepo;
import com.wipro.flightbooking.booking_ms.repository.TicketRepo;
import com.wipro.flightbooking.booking_ms.service.BookingService;
import com.wipro.flightbooking.booking_ms.service.FlightClient;
import com.wipro.flightbooking.booking_ms.util.AppConstant;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingServiceImpl.class);

    @Autowired
    private BookingRepo bookingRepo;

    @Autowired
    private TicketRepo ticketRepo;

    @Autowired
    private FlightClient flightClient;

    // Kafka: listen to payment result, update booking + generate ticket
    @KafkaListener(topics = "payment-result", groupId = "booking-group")
    public void consumePaymentResult(String message) {
        logger.info("Kafka received payment-result: {}", message);
        String[] parts = message.split(",");
        Long bookingId = Long.parseLong(parts[0]);
        String status  = parts[1];

        Optional<Booking> optional = bookingRepo.findById(bookingId);
        if (optional.isPresent()) {
            Booking booking = optional.get();
            booking.setStatus(status);
            bookingRepo.save(booking);
            logger.info("Booking {} updated to {}", bookingId, status);

            if (status.equals(AppConstant.STATUS_SUCCESS)) {
                Ticket ticket = new Ticket();
                ticket.setTicketNumber("TKT-" + booking.getId() + "-" + System.currentTimeMillis());
                ticket.setBookingId(booking.getId());
                ticket.setUserId(booking.getUserId());
                ticket.setFlightNumber(booking.getFlightNumber());
                ticket.setSource(booking.getSource());
                ticket.setDestination(booking.getDestination());
                ticket.setTravelDate(booking.getTravelDate());
                ticket.setAmount(booking.getAmount());
                ticket.setPaymentStatus(AppConstant.STATUS_SUCCESS);
                ticket.setGeneratedAt(LocalDateTime.now());
                ticketRepo.save(ticket);
                logger.info("Ticket generated for booking: {}", bookingId);
            }
        }
    }

    // Circuit Breaker protects Feign call to FLIGHT-MS
 // Circuit Breaker with fallback - when FLIGHT-MS is down
    @CircuitBreaker(name = "flightServiceCB", fallbackMethod = "flightSearchFallback")
    @Override
    public List<FlightSearchResponse> searchFlights(FlightSearchRequest request) {
        logger.info("Calling FLIGHT-MS via Feign");
        List<FlightSearchResponse> responses = flightClient.searchFlights(request);
        if (responses == null) {
            return new ArrayList<>();
        }
        return responses.stream()
                .filter(f -> f.getAvailableSeats() > 0)
                .collect(Collectors.toList());
    }

    // Fallback - runs when FLIGHT-MS is down
    public List<FlightSearchResponse> flightSearchFallback(
            FlightSearchRequest request, Throwable throwable) {
        logger.error("FLIGHT-MS is down: {}", throwable.getMessage());
        return new ArrayList<>();
    }

    @Override
    public BookingResponse initiateBooking(BookingRequest request) {
        logger.info("Initiating booking for user: {}", request.getUserId());
        Booking booking = new Booking();
        booking.setUserId(request.getUserId());
        booking.setFlightId(request.getFlightId());
        booking.setFlightNumber(request.getFlightNumber());
        booking.setSource(request.getSource());
        booking.setDestination(request.getDestination());
        booking.setTravelDate(request.getTravelDate());
        booking.setAmount(request.getAmount());
        booking.setStatus(AppConstant.STATUS_INITIATED);
        booking.setBookedAt(LocalDateTime.now());
        Booking saved = bookingRepo.save(booking);
        logger.info("Booking created with id: {}", saved.getId());
        return mapToResponse(saved);
    }

    @Override
    public BookingResponse getBookingById(Long bookingId) {
        Optional<Booking> optional = bookingRepo.findById(bookingId);
        return optional.map(this::mapToResponse).orElse(null);
    }

    @Override
    public List<BookingResponse> getBookingsByUserId(Long userId) {
        return bookingRepo.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponse updateBookingStatus(Long bookingId, String status) {
        Optional<Booking> optional = bookingRepo.findById(bookingId);
        if (optional.isPresent()) {
            Booking booking = optional.get();
            booking.setStatus(status);
            return mapToResponse(bookingRepo.save(booking));
        }
        return null;
    }

    @Override
    public TicketResponse getTicketByBookingId(Long bookingId) {
        Optional<Ticket> optional = ticketRepo.findByBookingId(bookingId);
        if (optional.isPresent()) {
            Ticket ticket = optional.get();
            TicketResponse response = new TicketResponse();
            response.setTicketId(ticket.getId());
            response.setTicketNumber(ticket.getTicketNumber());
            response.setBookingId(ticket.getBookingId());
            response.setUserId(ticket.getUserId());
            response.setFlightNumber(ticket.getFlightNumber());
            response.setSource(ticket.getSource());
            response.setDestination(ticket.getDestination());
            response.setTravelDate(ticket.getTravelDate());
            response.setAmount(ticket.getAmount());
            response.setPaymentStatus(ticket.getPaymentStatus());
            response.setGeneratedAt(ticket.getGeneratedAt());
            return response;
        }
        return null;
    }

    private BookingResponse mapToResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getId());
        response.setUserId(booking.getUserId());
        response.setFlightId(booking.getFlightId());
        response.setFlightNumber(booking.getFlightNumber());
        response.setSource(booking.getSource());
        response.setDestination(booking.getDestination());
        response.setTravelDate(booking.getTravelDate());
        response.setAmount(booking.getAmount());
        response.setStatus(booking.getStatus());
        response.setBookedAt(booking.getBookedAt());
        return response;
    }
}
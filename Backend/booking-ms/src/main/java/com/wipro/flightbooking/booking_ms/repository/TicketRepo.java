package com.wipro.flightbooking.booking_ms.repository;

import com.wipro.flightbooking.booking_ms.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TicketRepo extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByBookingId(Long bookingId);
    Optional<Ticket> findByTicketNumber(String ticketNumber);
}
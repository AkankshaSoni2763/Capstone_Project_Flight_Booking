package com.wipro.flightbooking.flight_ms.repository;

import com.wipro.flightbooking.flight_ms.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FlightRepo extends JpaRepository<Flight, Long> {

    List<Flight> findBySourceAndDestinationAndFromDateLessThanEqualAndToDateGreaterThanEqual(
            String source,
            String destination,
            LocalDate travelDate1,
            LocalDate travelDate2
    );
}
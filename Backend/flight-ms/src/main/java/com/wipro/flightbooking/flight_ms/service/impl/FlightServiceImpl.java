package com.wipro.flightbooking.flight_ms.service.impl;

import com.wipro.flightbooking.flight_ms.dto.FlightSearchRequest;
import com.wipro.flightbooking.flight_ms.dto.FlightSearchResponse;
import com.wipro.flightbooking.flight_ms.entity.Airport;
import com.wipro.flightbooking.flight_ms.entity.Flight;
import com.wipro.flightbooking.flight_ms.repository.AirportRepo;
import com.wipro.flightbooking.flight_ms.repository.FlightRepo;
import com.wipro.flightbooking.flight_ms.service.FlightService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.Collections; 
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightServiceImpl implements FlightService {

    private static final Logger logger = LoggerFactory.getLogger(FlightServiceImpl.class);

    @Autowired
    private FlightRepo flightRepo;
    
    @Autowired
    private AirportRepo airportRepo;

//  airport
    @Override
    public List<Airport> searchAirports(String keyword) {
        if (keyword == null || keyword.trim().length() < 3) {
            return Collections.emptyList();
        }
        return airportRepo.findByCityContainingIgnoreCaseOrCodeContainingIgnoreCase(keyword, keyword);
    }
    
//  flight search
    @Override
    public List<FlightSearchResponse> searchFlights(FlightSearchRequest request) {
        logger.info("Searching flights from {} to {} on {}",
                request.getSource(), request.getDestination(), request.getTravelDate());

        List<Flight> flights = flightRepo
                .findBySourceAndDestinationAndFromDateLessThanEqualAndToDateGreaterThanEqual(
                        request.getSource(),
                        request.getDestination(),
                        request.getTravelDate(),
                        request.getTravelDate()
                );

        return flights.stream()
                .filter(flight -> (flight.getTotalSeats() - flight.getBookedSeats()) > 0)
                .map(flight -> mapToResponse(flight, request))
                .collect(Collectors.toList());
    }

    private FlightSearchResponse mapToResponse(Flight flight, FlightSearchRequest request) {
        FlightSearchResponse response = new FlightSearchResponse();
        response.setFlightId(flight.getId());
        response.setFlightNumber(flight.getFlightNumber());
        response.setAircraftName(flight.getAircraftName());
        response.setSource(flight.getSource());
        response.setDestination(flight.getDestination());
        response.setTravelDate(request.getTravelDate());

        int availableSeats = flight.getTotalSeats() - flight.getBookedSeats();
        response.setAvailableSeats(availableSeats);

        Double price = calculateDynamicPrice(flight, request);
        response.setFinalPrice(price);

        response.setDepartureTime(flight.getDepartureTime());  
        response.setArrivalTime(flight.getArrivalTime());  
        
        response.setAirlineLogo(flight.getAirlineLogo());
        
        
        return response;
    }


    private Double calculateDynamicPrice(Flight flight, FlightSearchRequest request) {
        Double price = flight.getBasePrice();

        DayOfWeek day = request.getTravelDate().getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            price = price * 1.20;
            logger.info("Weekend surcharge applied. New price: {}", price);
        }

        double bookedPercent = (double) flight.getBookedSeats() / flight.getTotalSeats() * 100;
        if (bookedPercent >= 70) {
            price = price * 1.15;
            logger.info("High demand surcharge applied. New price: {}", price);
        }

        return Math.round(price * 100.0) / 100.0;
    }

//  add,get flights
    @Override
    public Flight addFlight(Flight flight) {
        logger.info("Adding new flight: {}", flight.getFlightNumber());
        return flightRepo.save(flight);
    }

    @Override
    public List<Flight> getAllFlights() {
        return flightRepo.findAll();
    }
}
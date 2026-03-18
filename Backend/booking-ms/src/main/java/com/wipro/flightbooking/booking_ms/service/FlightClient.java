package com.wipro.flightbooking.booking_ms.service;

import com.wipro.flightbooking.booking_ms.dto.FlightSearchRequest;
import com.wipro.flightbooking.booking_ms.dto.FlightSearchResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

@FeignClient(name = "FLIGHT-MS")  
public interface FlightClient {
    @PostMapping("/api/flights/search")
    List<FlightSearchResponse> searchFlights(@RequestBody FlightSearchRequest request);
}
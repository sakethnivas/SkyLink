package com.example.SkyLink.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.example.SkyLink.dto.FlightSearchRequest;
import com.example.SkyLink.entity.Flight;
import com.example.SkyLink.service.FlightService;

@RestController
@RequestMapping("/api/flights")
public class FlightSearchController {

    private final FlightService flightService;

    public FlightSearchController(FlightService flightService) {
        this.flightService = flightService;
    }

    @PostMapping("/search")
    public ResponseEntity<List<Flight>> searchFlights(@Validated @RequestBody FlightSearchRequest request) {
        return ResponseEntity.ok(flightService.searchFlights(request));
    }
}
package com.example.SkyLink.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.example.SkyLink.entity.Flight;
import com.example.SkyLink.service.FlightService;

@RestController
@RequestMapping("/api/admin/flights")
public class FlightAdminController {

    private final FlightService flightService;

    public FlightAdminController(FlightService flightService) {
        this.flightService = flightService;
    }

    @PostMapping
    public ResponseEntity<Flight> createFlight(@Validated @RequestBody Flight flight) {
        return ResponseEntity.ok(flightService.createFlight(flight));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Flight> updateFlight(@PathVariable Long id,
                                               @Validated @RequestBody Flight flight) {
        return ResponseEntity.ok(flightService.updateFlight(id, flight));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(@PathVariable Long id) {
        flightService.deleteFlight(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<Flight>> listAll() {
        return ResponseEntity.ok(flightService.listAll());
    }

    @PatchMapping("/{id}/enabled")
    public ResponseEntity<Void> setEnabled(@PathVariable Long id,
                                           @RequestParam boolean enabled) {
        flightService.enableFlight(id, enabled);
        return ResponseEntity.noContent().build();
    }
}
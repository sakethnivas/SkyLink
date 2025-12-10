package com.example.SkyLink.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.SkyLink.entity.Flight;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findBySourceAirportAndDestinationAirportAndDepartureTimeBetweenAndEnabledTrue(
            String sourceAirport,
            String destinationAirport,
            LocalDateTime start,
            LocalDateTime end);
}

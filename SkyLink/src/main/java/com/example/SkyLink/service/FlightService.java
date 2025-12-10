package com.example.SkyLink.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.SkyLink.dto.FlightSearchRequest;
import com.example.SkyLink.entity.Flight;
import com.example.SkyLink.exception.ResourceNotFoundException;
import com.example.SkyLink.repository.FlightRepository;

@Service
@Transactional
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public Flight createFlight(Flight flight) {
        flight.setAvailableSeats(flight.getTotalSeats());
        return flightRepository.save(flight);
    }

    public Flight updateFlight(Long id, Flight update) {
        Flight existing = getFlightById(id);
        existing.setFlightNumber(update.getFlightNumber());
        existing.setAirline(update.getAirline());
        existing.setSourceAirport(update.getSourceAirport());
        existing.setDestinationAirport(update.getDestinationAirport());
        existing.setDepartureTime(update.getDepartureTime());
        existing.setArrivalTime(update.getArrivalTime());
        existing.setTotalSeats(update.getTotalSeats());
        existing.setAvailableSeats(update.getAvailableSeats());
        existing.setBaseFare(update.getBaseFare());
        existing.setEnabled(update.isEnabled());
        return flightRepository.save(existing);
    }

    public void deleteFlight(Long id) {
        flightRepository.deleteById(id);
    }

    public List<Flight> listAll() {
        return flightRepository.findAll();
    }

    public Flight getFlightById(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));
    }

    public void enableFlight(Long id, boolean enable) {
        Flight flight = getFlightById(id);
        flight.setEnabled(enable);
        flightRepository.save(flight);
    }

    public List<Flight> searchFlights(FlightSearchRequest request) {
        LocalDate date = request.getJourneyDate();
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);

        List<Flight> flights = flightRepository
                .findBySourceAirportAndDestinationAirportAndDepartureTimeBetweenAndEnabledTrue(
                        request.getSourceAirport(),
                        request.getDestinationAirport(),
                        startOfDay,
                        endOfDay);

        if (request.getAirline() != null && !request.getAirline().isEmpty()) {
            flights = flights.stream()
                    .filter(f -> f.getAirline().equalsIgnoreCase(request.getAirline()))
                    .toList();
        }

        return flights;
    }
}

package com.example.SkyLink.dto;

import java.util.List;

import jakarta.validation.constraints.NotNull;

public class BookingRequest {

    @NotNull
    private Long customerId;

    @NotNull
    private Long flightId;

    @NotNull
    private Integer numberOfSeats;

    private List<PassengerRequest> passengers;

    // getters and setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public Integer getNumberOfSeats() {
        return numberOfSeats;
    }

    public void setNumberOfSeats(Integer numberOfSeats) {
        this.numberOfSeats = numberOfSeats;
    }

    public List<PassengerRequest> getPassengers() {
        return passengers;
    }

    public void setPassengers(List<PassengerRequest> passengers) {
        this.passengers = passengers;
    }
}

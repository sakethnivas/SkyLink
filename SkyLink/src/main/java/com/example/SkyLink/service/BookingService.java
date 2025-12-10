package com.example.SkyLink.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.SkyLink.dto.BookingRequest;
import com.example.SkyLink.dto.BookingResponse;
import com.example.SkyLink.dto.PassengerRequest;
import com.example.SkyLink.entity.Booking;
import com.example.SkyLink.entity.BookingStatus;
import com.example.SkyLink.entity.Flight;
import com.example.SkyLink.entity.Passenger;
import com.example.SkyLink.entity.PaymentStatus;
import com.example.SkyLink.entity.User;
import com.example.SkyLink.exception.BadRequestException;
import com.example.SkyLink.exception.ResourceNotFoundException;
import com.example.SkyLink.repository.BookingRepository;
import com.example.SkyLink.repository.FlightRepository;
import com.example.SkyLink.repository.PassengerRepository;
import com.example.SkyLink.repository.UserRepository;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final FlightRepository flightRepository;
    private final PassengerRepository passengerRepository;

    public BookingService(BookingRepository bookingRepository, UserRepository userRepository,
                          FlightRepository flightRepository, PassengerRepository passengerRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.flightRepository = flightRepository;
        this.passengerRepository = passengerRepository;
    }

    public BookingResponse createBooking(BookingRequest request) {
        User customer = userRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found"));

        if (!flight.isEnabled()) {
            throw new BadRequestException("Flight is disabled");
        }

        if (flight.getAvailableSeats() < request.getNumberOfSeats()) {
            throw new BadRequestException("Not enough seats available");
        }

        // decrease seats
        flight.setAvailableSeats(flight.getAvailableSeats() - request.getNumberOfSeats());
        flightRepository.save(flight);

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setFlight(flight);
        booking.setNumberOfSeats(request.getNumberOfSeats());
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentStatus(PaymentStatus.PENDING);

        double totalAmount = request.getNumberOfSeats() * flight.getBaseFare();
        booking.setTotalAmount(totalAmount);

        // generate simple PNR
        booking.setPnr("PNR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        Booking saved = bookingRepository.save(booking);

        // passengers
        List<Passenger> passengers = new ArrayList<>();
        if (request.getPassengers() != null) {
            for (PassengerRequest pr : request.getPassengers()) {
                Passenger p = new Passenger();
                p.setFullName(pr.getFullName());
                p.setAge(pr.getAge());
                p.setGender(pr.getGender());
                p.setIdProofType(pr.getIdProofType());
                p.setIdProofNumber(pr.getIdProofNumber());
                p.setBooking(saved);
                passengers.add(p);
            }
        }
        passengerRepository.saveAll(passengers);
        saved.setPassengers(passengers);

        return toResponse(saved);
    }

    public BookingResponse getByPnr(String pnr) {
        Booking booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with PNR: " + pnr));
        return toResponse(booking);
    }

    public List<BookingResponse> getByCustomerId(Long customerId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        List<Booking> bookings = bookingRepository.findByCustomer(customer);

        return bookings.stream().map(this::toResponse).toList();
    }

    public BookingResponse cancelBooking(String pnr) {
        Booking booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with PNR: " + pnr));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        // release seats
        Flight flight = booking.getFlight();
        flight.setAvailableSeats(flight.getAvailableSeats() + booking.getNumberOfSeats());
        flightRepository.save(flight);

        Booking saved = bookingRepository.save(booking);
        return toResponse(saved);
    }

    public BookingResponse updatePaymentStatus(String pnr, PaymentStatus paymentStatus) {
        Booking booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with PNR: " + pnr));

        booking.setPaymentStatus(paymentStatus);
        if (paymentStatus == PaymentStatus.CONFIRMED) {
            booking.setStatus(BookingStatus.CONFIRMED);
        }
        Booking saved = bookingRepository.save(booking);
        return toResponse(saved);
    }

    private BookingResponse toResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setPnr(booking.getPnr());
        response.setStatus(booking.getStatus().name());
        response.setPaymentStatus(booking.getPaymentStatus().name());
        response.setFlightId(booking.getFlight().getId());
        response.setCustomerId(booking.getCustomer().getId());
        response.setNumberOfSeats(booking.getNumberOfSeats());
        response.setTotalAmount(booking.getTotalAmount());
        response.setBookingTime(booking.getBookingTime());

        if (booking.getPassengers() != null) {
            List<PassengerRequest> prs = booking.getPassengers().stream().map(p -> {
                PassengerRequest pr = new PassengerRequest();
                pr.setFullName(p.getFullName());
                pr.setAge(p.getAge());
                pr.setGender(p.getGender());
                pr.setIdProofType(p.getIdProofType());
                pr.setIdProofNumber(p.getIdProofNumber());
                return pr;
            }).toList();
            response.setPassengers(prs);
        }
        return response;
    }
}
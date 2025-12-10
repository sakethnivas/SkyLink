package com.example.SkyLink.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.SkyLink.entity.Booking;
import com.example.SkyLink.entity.User;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByPnr(String pnr);

    List<Booking> findByCustomer(User customer);
}

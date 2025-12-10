package com.example.SkyLink.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.SkyLink.entity.Passenger;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {
}

package com.example.SkyLink.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.example.SkyLink.dto.BookingResponse;
import com.example.SkyLink.dto.PaymentUpdateRequest;
import com.example.SkyLink.entity.PaymentStatus;
import com.example.SkyLink.service.BookingService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final BookingService bookingService;

    public PaymentController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Simulate payment status update
    @PostMapping("/update")
    public ResponseEntity<BookingResponse> updatePayment(@Validated @RequestBody PaymentUpdateRequest request) {
        PaymentStatus status = PaymentStatus.valueOf(request.getPaymentStatus().toUpperCase());
        BookingResponse response = bookingService.updatePaymentStatus(request.getPnr(), status);
        return ResponseEntity.ok(response);
    }
}
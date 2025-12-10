package com.example.SkyLink.dto;

import jakarta.validation.constraints.NotBlank;

public class PaymentUpdateRequest {

    @NotBlank
    private String pnr;

    @NotBlank
    private String paymentStatus; // PENDING / CONFIRMED / FAILED

    // getters and setters
    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
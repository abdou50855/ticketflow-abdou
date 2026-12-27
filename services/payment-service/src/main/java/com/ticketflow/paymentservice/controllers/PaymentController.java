package com.ticketflow.paymentservice.controllers;

import com.ticketflow.paymentservice.entities.Payment;
import com.ticketflow.paymentservice.services.PaymentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER', 'CUSTOMER')")
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER', 'CUSTOMER')")
    public Payment getPaymentById(@PathVariable Long id) {
        return paymentService.getPaymentById(id);
    }

    @PostMapping("/pay")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public Payment payBooking(@RequestBody Map<String, Object> payload) {
        Long bookingId = Long.valueOf(payload.get("bookingId").toString());
        Double amount = payload.get("amount") != null ? Double.valueOf(payload.get("amount").toString()) : 0.0;
        boolean success = payload.get("success") == null || Boolean.parseBoolean(payload.get("success").toString());
        return paymentService.processBookingPayment(bookingId, amount, success);
    }
}

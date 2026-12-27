package com.ticketflow.paymentservice.services;

import com.ticketflow.paymentservice.entities.Payment;
import com.ticketflow.paymentservice.kafka.PaymentProducer;
import com.ticketflow.paymentservice.repos.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentProducer paymentProducer;

    public PaymentService(PaymentRepository paymentRepository, PaymentProducer paymentProducer) {
        this.paymentRepository = paymentRepository;
        this.paymentProducer = paymentProducer;
    }

    public Payment registerPendingPayment(Long bookingId, Double amount) {
        return paymentRepository.findByBookingId(bookingId)
                .orElseGet(() -> paymentRepository.save(new Payment(bookingId, amount, "PENDING")));
    }

    public Payment processBookingPayment(Long bookingId, Double amount, boolean paymentSuccess) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseGet(() -> new Payment(bookingId, amount, "PENDING"));

        // Idempotence si déjà traité définitivement
        if ("SUCCEEDED".equals(payment.getStatus()) || "FAILED".equals(payment.getStatus())) {
            return payment;
        }

        payment.setAmount(amount);
        payment.setStatus(paymentSuccess ? "SUCCEEDED" : "FAILED");
        Payment saved = paymentRepository.save(payment);

        if (paymentSuccess) {
            String resultJson = "{\"event\":\"PaymentSucceeded\",\"bookingId\":" + bookingId + ",\"paymentId\":" + saved.getId() + "}";
            paymentProducer.publishPaymentSucceeded(String.valueOf(bookingId), resultJson);
        } else {
            String resultJson = "{\"event\":\"PaymentFailed\",\"bookingId\":" + bookingId + ",\"paymentId\":" + saved.getId() + "}";
            paymentProducer.publishPaymentFailed(String.valueOf(bookingId), resultJson);
        }
        return saved;
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paiement introuvable : " + id));
    }
}

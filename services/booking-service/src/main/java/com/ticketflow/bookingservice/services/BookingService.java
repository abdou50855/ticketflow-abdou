package com.ticketflow.bookingservice.services;

import com.ticketflow.bookingservice.clients.EventClient;
import com.ticketflow.bookingservice.dtos.EventResponse;
import com.ticketflow.bookingservice.entities.Booking;
import com.ticketflow.bookingservice.kafka.BookingEventPublisher;
import com.ticketflow.bookingservice.repos.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository repo;
    private final EventClient eventClient;
    private final BookingEventPublisher eventPublisher;

    public BookingService(BookingRepository repo, EventClient eventClient, BookingEventPublisher eventPublisher) {
        this.repo = repo;
        this.eventClient = eventClient;
        this.eventPublisher = eventPublisher;
    }

    public List<Booking> getAll() {
        return repo.findAll();
    }

    public Booking create(Booking booking) {
        EventResponse event = eventClient.getById(booking.getEventId());

        booking.setStatus("PENDING");
        Booking saved = repo.save(booking);

        String json = "{\"event\":\"BookingCreated\",\"bookingId\":" + saved.getId() + "}";
        eventPublisher.publishBookingCreated(saved.getId(), json);

        return saved;
    }

    public void confirmBooking(Long bookingId) {
        repo.findById(bookingId).ifPresent(booking -> {
            if (!"PENDING".equals(booking.getStatus())) {
                return;
            }
            booking.setStatus("CONFIRMED");
            repo.save(booking);
            System.out.println("✅ Réservation " + bookingId + " confirmée !");
            String json = "{\"event\":\"BookingConfirmed\",\"bookingId\":" + bookingId + "}";
            eventPublisher.publishBookingConfirmed(bookingId, json);
        });
    }

    public void cancelBooking(Long bookingId) {
        repo.findById(bookingId).ifPresent(booking -> {
            if (!"PENDING".equals(booking.getStatus())) {
                return;
            }
            booking.setStatus("CANCELLED");
            repo.save(booking);
            System.out.println("❌ Réservation " + bookingId + " annulée !");
            String json = "{\"event\":\"BookingCancelled\",\"bookingId\":" + bookingId + "}";
            eventPublisher.publishBookingCancelled(bookingId, json);
        });
    }
}

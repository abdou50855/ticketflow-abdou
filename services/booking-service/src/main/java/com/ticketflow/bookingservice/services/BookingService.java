package com.ticketflow.bookingservice.services;

import com.ticketflow.bookingservice.clients.EventClient;
import com.ticketflow.bookingservice.dtos.EventResponse;
import com.ticketflow.bookingservice.entities.Booking;
import com.ticketflow.bookingservice.kafka.BookingEventPublisher;
import com.ticketflow.bookingservice.repos.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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

    public List<Booking> getByCustomerUsername(String username) {
        return repo.findByCustomerUsername(username);
    }

    public Booking create(Booking booking, String customerUsername) {
        EventResponse event = eventClient.getById(booking.getEventId());
        int qty = Math.max(1, booking.getQuantity());
        double unitPrice = event != null ? Math.max(0.0, event.getPrice()) : 0.0;
        boolean isFreeEvent = (event != null && event.isFree()) || unitPrice <= 0.0;

        booking.setCustomerUsername(customerUsername);
        booking.setQuantity(qty);
        booking.setEventTitle(event != null ? event.getTitle() : "Événement #" + booking.getEventId());
        booking.setTotalAmount(unitPrice * qty);

        if (isFreeEvent) {
            booking.setStatus("CONFIRMED");
            Booking saved = repo.save(booking);
            String json = "{\"event\":\"BookingConfirmed\",\"bookingId\":" + saved.getId()
                    + ",\"customerUsername\":\"" + saved.getCustomerUsername() + "\",\"free\":true}";
            eventPublisher.publishBookingConfirmed(saved.getId(), json);
            return saved;
        }

        booking.setStatus("PENDING");
        Booking saved = repo.save(booking);

        String json = "{\"event\":\"BookingCreated\",\"bookingId\":" + saved.getId()
                + ",\"customerUsername\":\"" + saved.getCustomerUsername()
                + "\",\"amount\":" + saved.getTotalAmount() + "}";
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
            String json = "{\"event\":\"BookingConfirmed\",\"bookingId\":" + bookingId
                    + ",\"customerUsername\":\"" + booking.getCustomerUsername() + "\"}";
            eventPublisher.publishBookingConfirmed(bookingId, json);
        });
    }

    public void cancelBooking(Long bookingId) {
        repo.findById(bookingId).ifPresent(booking -> {
            if ("CANCELLED".equals(booking.getStatus())) {
                return;
            }
            booking.setStatus("CANCELLED");
            repo.save(booking);
            System.out.println("❌ Réservation " + bookingId + " annulée !");
            String json = "{\"event\":\"BookingCancelled\",\"bookingId\":" + bookingId
                    + ",\"customerUsername\":\"" + booking.getCustomerUsername() + "\"}";
            eventPublisher.publishBookingCancelled(bookingId, json);
        });
    }

    public Optional<Booking> cancelByCustomer(Long bookingId, String username, boolean isAdmin) {
        return repo.findById(bookingId).map(booking -> {
            if (!isAdmin && booking.getCustomerUsername() != null && !booking.getCustomerUsername().equals(username)) {
                throw new SecurityException("Vous ne pouvez annuler que vos propres réservations.");
            }
            if (!"CANCELLED".equals(booking.getStatus())) {
                booking.setStatus("CANCELLED");
                repo.save(booking);
                String json = "{\"event\":\"BookingCancelled\",\"bookingId\":" + bookingId
                        + ",\"customerUsername\":\"" + booking.getCustomerUsername() + "\"}";
                eventPublisher.publishBookingCancelled(bookingId, json);
            }
            return booking;
        });
    }
}

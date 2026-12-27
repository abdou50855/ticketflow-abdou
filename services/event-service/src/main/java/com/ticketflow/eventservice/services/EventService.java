package com.ticketflow.eventservice.services;

import com.ticketflow.eventservice.entities.Event;
import com.ticketflow.eventservice.kafka.EventProducer;
import com.ticketflow.eventservice.repos.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository repo;
    private final EventProducer eventProducer;

    public EventService(EventRepository repo, EventProducer eventProducer) {
        this.repo = repo;
        this.eventProducer = eventProducer;
    }

    public List<Event> getAll() {
        return repo.findAll();
    }

    public List<Event> getByOrganizer(String organizerUsername) {
        return repo.findByOrganizerUsername(organizerUsername);
    }

    public Optional<Event> getById(Long id) {
        return repo.findById(id);
    }

    public Event create(Event event, String currentUsername, boolean isAdmin) {
        if (!isAdmin || event.getOrganizerUsername() == null || event.getOrganizerUsername().isBlank()) {
            event.setOrganizerUsername(currentUsername);
        }
        event.setPrice(Math.max(0.0, event.getPrice()));
        Event saved = repo.save(event);

        String json = "{\"event\":\"EventPublished\",\"eventId\":" + saved.getId()
                + ",\"free\":" + saved.isFree()
                + ",\"organizer\":\"" + saved.getOrganizerUsername() + "\"}";
        eventProducer.publishEventPublished(saved.getId(), json);

        return saved;
    }

    public Optional<Event> update(Long id, Event eventDetails) {
        return repo.findById(id).map(event -> {
            event.setTitle(eventDetails.getTitle());
            event.setDescription(eventDetails.getDescription());
            event.setVenue(eventDetails.getVenue());
            event.setDate(eventDetails.getDate());
            event.setCapacity(eventDetails.getCapacity());
            event.setPrice(Math.max(0.0, eventDetails.getPrice()));
            if (eventDetails.getOrganizerUsername() != null && !eventDetails.getOrganizerUsername().isBlank()) {
                event.setOrganizerUsername(eventDetails.getOrganizerUsername());
            }
            return repo.save(event);
        });
    }

    public boolean delete(Long id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);

        String json = "{\"event\":\"EventCancelled\",\"eventId\":" + id + "}";
        eventProducer.publishEventCancelled(id, json);

        return true;
    }
}

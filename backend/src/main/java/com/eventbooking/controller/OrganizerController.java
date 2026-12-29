package com.eventbooking.controller;

import com.eventbooking.dto.EventRequest;
import com.eventbooking.entity.AppUser;
import com.eventbooking.entity.Event;
import com.eventbooking.repository.EventCategoryRepository;
import com.eventbooking.repository.EventRepository;
import com.eventbooking.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/organizer")
public class OrganizerController {
    private final EventRepository events;
    private final EventCategoryRepository categories;
    private final UserRepository users;

    public OrganizerController(EventRepository events, EventCategoryRepository categories, UserRepository users) {
        this.events = events;
        this.categories = categories;
        this.users = users;
    }

    @GetMapping("/events")
    public List<Event> myEvents(Authentication authentication) {
        AppUser organizer = currentOrganizer(authentication);
        return events.findByOrganizer_IdOrderByEventDateAsc(organizer.getId());
    }

    @PostMapping("/events")
    @Transactional
    public Event createEvent(@Valid @RequestBody EventRequest request, Authentication authentication) {
        AppUser organizer = currentOrganizer(authentication);
        Event event = new Event();
        applyEvent(event, request);
        event.setAvailableTickets(request.capacity());
        event.setOrganizer(organizer);
        return events.save(event);
    }

    @PutMapping("/events/{id}")
    @Transactional
    public Event updateEvent(@PathVariable Long id, @Valid @RequestBody EventRequest request,
                             Authentication authentication) {
        AppUser organizer = currentOrganizer(authentication);
        Event event = events.findByIdAndOrganizer_Id(id, organizer.getId()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        int bookedTickets = event.getCapacity() - event.getAvailableTickets();
        if (request.capacity() < bookedTickets) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capacity cannot be below already booked tickets");
        }
        applyEvent(event, request);
        event.setAvailableTickets(request.capacity() - bookedTickets);
        return events.save(event);
    }

    @DeleteMapping("/events/{id}")
    @Transactional
    public void deactivateEvent(@PathVariable Long id, Authentication authentication) {
        AppUser organizer = currentOrganizer(authentication);
        Event event = events.findByIdAndOrganizer_Id(id, organizer.getId()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        event.setActive(false);
        events.save(event);
    }

    private AppUser currentOrganizer(Authentication authentication) {
        return users.findByEmail(authentication.getName()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Organizer account not found"));
    }

    private void applyEvent(Event event, EventRequest request) {
        event.setName(request.name());
        event.setDescription(request.description());
        event.setVenue(request.venue());
        event.setEventDate(request.eventDate());
        event.setCapacity(request.capacity());
        event.setTicketPrice(request.ticketPrice());
        event.setImageUrl(request.imageUrl());
        event.setActive(request.active());
        event.setCategory(categories.findById(request.categoryId()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category")));
    }
}

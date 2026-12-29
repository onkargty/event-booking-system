package com.eventbooking.controller;

import com.eventbooking.dto.EventRequest;
import com.eventbooking.dto.CategoryRequest;
import com.eventbooking.entity.*;
import com.eventbooking.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final EventRepository events;
    private final EventCategoryRepository categories;
    private final BookingRepository bookings;
    private final UserRepository users;
    private final ContactMessageRepository contactMessages;

    public AdminController(EventRepository events, EventCategoryRepository categories,
                           BookingRepository bookings, UserRepository users,
                           ContactMessageRepository contactMessages) {
        this.events = events;
        this.categories = categories;
        this.bookings = bookings;
        this.users = users;
        this.contactMessages = contactMessages;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", users.count());
        stats.put("totalEvents", events.count());
        stats.put("totalBookings", bookings.count());
        stats.put("confirmedBookings", bookings.countByStatus(BookingStatus.CONFIRMED));
        stats.put("cancelledBookings", bookings.countByStatus(BookingStatus.CANCELLED));
        stats.put("upcomingEvents", events.countByActiveTrueAndEventDateAfter(java.time.LocalDateTime.now()));
        stats.put("eventBookingStats", bookings.findEventBookingStats(BookingStatus.CONFIRMED, BookingStatus.CANCELLED)
            .stream().map(event -> Map.of(
            "eventId", event.getEventId(),
            "eventName", event.getEventName(),
            "confirmedBookings", event.getConfirmedBookings(),
            "cancelledBookings", event.getCancelledBookings()
        )).toList());
        return stats;
    }

    @GetMapping("/events")
    public List<Event> allEvents() { return events.findAll(); }

    @GetMapping("/users")
    public List<AppUser> users() { return users.findAll(); }

    @GetMapping("/bookings")
    public List<Booking> allBookings() { return bookings.findAll(); }

    @GetMapping("/contact-messages")
    public List<ContactMessage> contactMessages() {
        return contactMessages.findAllByOrderBySubmittedAtDesc();
    }

    @PostMapping("/categories")
    public EventCategory createCategory(@Valid @RequestBody CategoryRequest request) {
        String name = request.name().trim();
        if (categories.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }
        return categories.save(new EventCategory(name));
    }

    @PutMapping("/categories/{id}")
    public EventCategory updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        EventCategory category = categories.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        String name = request.name().trim();
        if (categories.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }
        category.setName(name);
        return categories.save(category);
    }

    @DeleteMapping("/categories/{id}")
    public void deleteCategory(@PathVariable Long id) {
        EventCategory category = categories.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        if (events.existsByCategory_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete a category used by events");
        }
        categories.delete(category);
    }

    @PostMapping("/events")
    public Event createEvent(@Valid @RequestBody EventRequest request) {
        Event event = new Event();
        applyEvent(event, request);
        event.setAvailableTickets(request.capacity());
        return events.save(event);
    }

    @PutMapping("/events/{id}")
    public Event updateEvent(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        Event event = events.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        int bookedTickets = event.getCapacity() - event.getAvailableTickets();
        applyEvent(event, request);
        if (request.capacity() < bookedTickets) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capacity cannot be below already booked tickets");
        }
        event.setAvailableTickets(request.capacity() - bookedTickets);
        return events.save(event);
    }

    @DeleteMapping("/events/{id}")
    public void deleteEvent(@PathVariable Long id) {
        Event event = events.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        event.setActive(false);
        events.save(event);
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
        if (request.categoryId() != null) {
            event.setCategory(categories.findById(request.categoryId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category")));
        }
    }
}

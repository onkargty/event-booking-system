package com.eventbooking.controller;

import com.eventbooking.dto.BookingRequest;
import com.eventbooking.entity.*;
import com.eventbooking.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingRepository bookings;
    private final EventRepository events;
    private final UserRepository users;

    public BookingController(BookingRepository bookings, EventRepository events, UserRepository users) {
        this.bookings = bookings;
        this.events = events;
        this.users = users;
    }

    @GetMapping("/my")
    public List<Booking> myBookings(Authentication authentication) {
        AppUser user = currentUser(authentication);
        return bookings.findByUserIdOrderByBookingTimeDesc(user.getId());
    }

    @GetMapping("/{id}")
    public Booking getBooking(@PathVariable Long id, Authentication authentication) {
        AppUser user = currentUser(authentication);
        Booking booking = bookings.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (!booking.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own bookings");
        }
        return booking;
    }

    @PostMapping("/events/{eventId}")
    @Transactional
    public Booking createForEvent(@PathVariable Long eventId,
                                  @Valid @RequestBody BookingRequest request,
                                  Authentication authentication) {
        AppUser user = currentUser(authentication);
        Event event = events.findById(eventId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        if (!event.isActive() || event.getEventDate().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event is inactive or in the past");
        }
        if (request.quantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ticket quantity must be greater than zero");
        }
        if (request.quantity() > event.getAvailableTickets()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough tickets available");
        }

        event.setAvailableTickets(event.getAvailableTickets() - request.quantity());
        events.save(event);

        Booking booking = new Booking();
        booking.setBookingReference("EB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTicketQuantity(request.quantity());
        booking.setTotalAmount(event.getTicketPrice().multiply(java.math.BigDecimal.valueOf(request.quantity())));
        booking.setStatus(BookingStatus.CONFIRMED);
        return bookings.save(booking);
    }

    @PutMapping("/{id}/cancel")
    @Transactional
    public Booking cancel(@PathVariable Long id, Authentication authentication) {
        AppUser user = currentUser(authentication);
        Booking booking = bookings.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (!booking.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only cancel your own bookings");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking is already cancelled");
        }
        if (booking.getEvent().getEventDate().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot cancel a past event");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        Event event = booking.getEvent();
        event.setAvailableTickets(event.getAvailableTickets() + booking.getTicketQuantity());
        events.save(event);
        return bookings.save(booking);
    }

    private AppUser currentUser(Authentication authentication) {
        return users.findByEmail(authentication.getName()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}

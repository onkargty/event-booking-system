package com.eventbooking.controller;

import com.eventbooking.entity.Event;
import com.eventbooking.repository.EventRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventRepository events;
    public EventController(EventRepository events) { this.events = events; }

    @GetMapping
    public List<Event> list(
        @RequestParam(required=false) String search,
        @RequestParam(required=false) Long categoryId,
        @RequestParam(required=false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDateTime dateTime = date == null ? null : date.atStartOfDay();
        LocalDateTime dateEnd = dateTime == null ? null : dateTime.plusDays(1);
        return events.search(search, categoryId, dateTime, dateEnd);
    }

    @GetMapping("/{id}")
    public Event get(@PathVariable Long id) {
        return events.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }
}

package com.eventbooking.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(length = 2000)
    private String description;
    private String venue;
    @Column(name = "event_date")
    private LocalDateTime eventDate;
    @Column(nullable = false)
    private Integer capacity;
    @Column(nullable = false)
    private Integer availableTickets;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketPrice;
    @Column(length = 1000)
    private String imageUrl;
    private boolean active = true;
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private EventCategory category;
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "organizer_id")
    private AppUser organizer;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public LocalDateTime getEventDate() { return eventDate; }
    public void setEventDate(LocalDateTime eventDate) { this.eventDate = eventDate; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Integer getAvailableTickets() { return availableTickets; }
    public void setAvailableTickets(Integer availableTickets) { this.availableTickets = availableTickets; }
    public BigDecimal getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(BigDecimal ticketPrice) { this.ticketPrice = ticketPrice; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public EventCategory getCategory() { return category; }
    public void setCategory(EventCategory category) { this.category = category; }
    public AppUser getOrganizer() { return organizer; }
    public void setOrganizer(AppUser organizer) { this.organizer = organizer; }
}

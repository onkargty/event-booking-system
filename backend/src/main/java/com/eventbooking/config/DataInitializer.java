package com.eventbooking.config;

import com.eventbooking.entity.*;
import com.eventbooking.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Profile({"dev", "h2"})
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final EventCategoryRepository categories;
    private final EventRepository events;
    private final PasswordEncoder encoder;

    public DataInitializer(UserRepository users, EventCategoryRepository categories,
                           EventRepository events, PasswordEncoder encoder) {
        this.users = users;
        this.categories = categories;
        this.events = events;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        seedUser("System Admin", "admin@eventbooking.com", "admin123", Role.ADMIN);
        seedUser("Demo User", "user@eventbooking.com", "user123", Role.USER);
        seedUser("Demo Organizer", "organizer@eventbooking.com", "organizer123", Role.ORGANIZER);
        for (String category : List.of("Music", "Technology", "Sports", "Business")) {
            if (!categories.existsByNameIgnoreCase(category)) {
                categories.save(new EventCategory(category));
            }
        }
        seedIfMissing("Sunset Music Festival", "An unforgettable evening of live music.", "Mumbai, Jio Gardens",
                "Music", 30, 30, 499, "https://images.unsplash.com/photo-1501281668745-f7f57925c3b4");
        seedIfMissing("Java & AI Summit", "Learn about modern Java and artificial intelligence.", "Pune, Convention Centre",
                "Technology", 30, 200, 799, "https://images.unsplash.com/photo-1540575467063-178a50c2df87");
        seedIfMissing("City Marathon", "Run together for health and community spirit.", "Bengaluru, Cubbon Park",
                "Sports", 30, 500, 299, "https://images.unsplash.com/photo-1552674605-db6ffd4facb5");
        seedIfMissing("AI & Robotics Expo", "Explore practical AI, robotics, and emerging technology.", "Bengaluru, Tech Park",
                "Technology", 45, 250, 599, "https://images.unsplash.com/photo-1485827404703-89b55fcc595e");
        seedIfMissing("City Cup Cricket Final", "Watch the season's top teams compete for the city cup.", "Mumbai, Wankhede Stadium",
                "Sports", 60, 500, 999, "https://images.unsplash.com/photo-1531415074968-036ba1b575da");
        seedIfMissing("Startup Founders Forum", "Meet founders and investors building the next generation of companies.", "Hyderabad, HITEX",
                "Business", 75, 180, 1299, "https://images.unsplash.com/photo-1517245386807-bb43f82c33c4");
    }

    private void seedUser(String name, String email, String password, Role role) {
        if (users.findByEmail(email).isPresent()) return;
        AppUser user = new AppUser();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        user.setRole(role);
        users.save(user);
    }

    private void seedIfMissing(String name, String desc, String venue, String categoryName,
                               int daysUntilEvent, int capacity, int price, String image) {
        if (events.existsByNameIgnoreCase(name)) return;
        Event event = new Event();
        event.setName(name);
        event.setDescription(desc);
        event.setVenue(venue);
        event.setEventDate(LocalDateTime.now().plusDays(daysUntilEvent));
        event.setCapacity(capacity);
        event.setAvailableTickets(capacity);
        event.setTicketPrice(BigDecimal.valueOf(price));
        event.setImageUrl(image);
        event.setActive(true);
        event.setCategory(categories.findByNameIgnoreCase(categoryName).orElseThrow(() ->
            new IllegalStateException("Missing demo event category: " + categoryName)));
        events.save(event);
    }
}

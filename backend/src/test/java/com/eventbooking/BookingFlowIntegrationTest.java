package com.eventbooking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("h2")
class BookingFlowIntegrationTest {
    @Autowired
    private TestRestTemplate http;

    @Test
    void userCanBookViewAndCancelAndAnotherUserCannotViewBooking() {
        String ownerEmail = "owner-" + UUID.randomUUID() + "@example.test";
        String ownerToken = register("owner", ownerEmail);
        String otherToken = register("other", "other-" + UUID.randomUUID() + "@example.test");

        ResponseEntity<List<Map<String, Object>>> eventResponse = http.exchange(
            "/api/events", HttpMethod.GET, null, new ParameterizedTypeReference<>() {});
        assertThat(eventResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        Map<String, Object> event = eventResponse.getBody().get(0);
        long eventId = ((Number) event.get("id")).longValue();
        int ticketsBefore = ((Number) event.get("availableTickets")).intValue();

        ResponseEntity<Map<String, Object>> bookingResponse = http.exchange(
            "/api/bookings/events/" + eventId,
            HttpMethod.POST,
            new HttpEntity<>(Map.of("quantity", 2), bearer(ownerToken)),
            new ParameterizedTypeReference<>() {});
        assertThat(bookingResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        Map<String, Object> booking = bookingResponse.getBody();
        long bookingId = ((Number) booking.get("id")).longValue();
        assertThat(booking.get("bookingReference").toString()).startsWith("EB-");
        assertThat(booking.get("status")).isEqualTo("CONFIRMED");

        ResponseEntity<Map<String, Object>> detailResponse = http.exchange(
            "/api/bookings/" + bookingId, HttpMethod.GET,
            new HttpEntity<>(null, bearer(ownerToken)), new ParameterizedTypeReference<>() {});
        assertThat(detailResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<Map<String, Object>> forbiddenResponse = http.exchange(
            "/api/bookings/" + bookingId, HttpMethod.GET,
            new HttpEntity<>(null, bearer(otherToken)), new ParameterizedTypeReference<>() {});
        assertThat(forbiddenResponse.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        ResponseEntity<List<Map<String, Object>>> myBookings = http.exchange(
            "/api/bookings/my", HttpMethod.GET,
            new HttpEntity<>(null, bearer(ownerToken)), new ParameterizedTypeReference<>() {});
        assertThat(myBookings.getBody()).hasSize(1);

        ResponseEntity<Map<String, Object>> cancellation = http.exchange(
            "/api/bookings/" + bookingId + "/cancel", HttpMethod.PUT,
            new HttpEntity<>(null, bearer(ownerToken)), new ParameterizedTypeReference<>() {});
        assertThat(cancellation.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(cancellation.getBody().get("status")).isEqualTo("CANCELLED");

        ResponseEntity<Map<String, Object>> updatedEvent = http.getForEntity(
            "/api/events/" + eventId, (Class<Map<String, Object>>) (Class<?>) Map.class);
        assertThat(((Number) updatedEvent.getBody().get("availableTickets")).intValue()).isEqualTo(ticketsBefore);

        ResponseEntity<Map<String, Object>> secondCancellation = http.exchange(
            "/api/bookings/" + bookingId + "/cancel", HttpMethod.PUT,
            new HttpEntity<>(null, bearer(ownerToken)), new ParameterizedTypeReference<>() {});
        assertThat(secondCancellation.getStatusCode())
            .as("second cancellation response: %s", secondCancellation.getBody())
            .isEqualTo(HttpStatus.BAD_REQUEST);
        ResponseEntity<Map<String, Object>> afterSecondCancellation = http.exchange(
            "/api/bookings/" + bookingId, HttpMethod.GET,
            new HttpEntity<>(null, bearer(login(ownerEmail))), new ParameterizedTypeReference<>() {});
        assertThat(afterSecondCancellation.getBody().get("status")).isEqualTo("CANCELLED");
    }

    @Test
    void adminCanCancelAnyBookingAndRestoreEventAvailability() {
        String ownerToken = register("owner", "admin-cancel-" + UUID.randomUUID() + "@example.test");
        ResponseEntity<List<Map<String, Object>>> eventResponse = http.exchange(
            "/api/events", HttpMethod.GET, null, new ParameterizedTypeReference<>() {});
        Map<String, Object> event = eventResponse.getBody().get(0);
        long eventId = ((Number) event.get("id")).longValue();
        int ticketsBefore = ((Number) event.get("availableTickets")).intValue();
        assertThat(ticketsBefore).isPositive();

        ResponseEntity<Map<String, Object>> bookingResponse = http.exchange(
            "/api/bookings/events/" + eventId,
            HttpMethod.POST,
            new HttpEntity<>(Map.of("quantity", 1), bearer(ownerToken)),
            new ParameterizedTypeReference<>() {});
        long bookingId = ((Number) bookingResponse.getBody().get("id")).longValue();

        ResponseEntity<Map<String, Object>> adminLogin = http.postForEntity(
            "/api/auth/login",
            Map.of("email", "admin@eventbooking.com", "password", "admin123"),
            (Class<Map<String, Object>>) (Class<?>) Map.class);
        String adminToken = adminLogin.getBody().get("token").toString();
        ResponseEntity<Map<String, Object>> cancellation = http.exchange(
            "/api/bookings/" + bookingId + "/cancel", HttpMethod.PUT,
            new HttpEntity<>(null, bearer(adminToken)), new ParameterizedTypeReference<>() {});

        assertThat(cancellation.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(cancellation.getBody().get("status")).isEqualTo("CANCELLED");
        ResponseEntity<Map<String, Object>> updatedEvent = http.getForEntity(
            "/api/events/" + eventId, (Class<Map<String, Object>>) (Class<?>) Map.class);
        assertThat(((Number) updatedEvent.getBody().get("availableTickets")).intValue()).isEqualTo(ticketsBefore);
    }

    private String register(String prefix, String email) {
        ResponseEntity<Map<String, Object>> response = http.postForEntity(
            "/api/auth/register",
            Map.of("name", prefix, "email", email, "password", "test-password"),
            (Class<Map<String, Object>>) (Class<?>) Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody().get("token").toString();
    }

    private String login(String email) {
        ResponseEntity<Map<String, Object>> response = http.postForEntity(
            "/api/auth/login",
            Map.of("email", email, "password", "test-password"),
            (Class<Map<String, Object>>) (Class<?>) Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody().get("token").toString();
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}

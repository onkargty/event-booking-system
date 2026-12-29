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

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("h2")
class OrganizerAccessIntegrationTest {
    @Autowired
    private TestRestTemplate http;

    @Test
    void organizerSignInIsRoleCheckedAndOrganizerCanOnlyManageOwnEvents() {
        ResponseEntity<Map<String, Object>> organizerLogin = login("organizer", "organizer@eventbooking.com", "organizer123");
        assertThat(organizerLogin.getStatusCode()).isEqualTo(HttpStatus.OK);
        String organizerToken = organizerLogin.getBody().get("token").toString();

        ResponseEntity<Map<String, Object>> roleMismatch = login("admin", "organizer@eventbooking.com", "organizer123");
        assertThat(roleMismatch.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        ResponseEntity<Map<String, Object>> adminLogin = login("admin", "admin@eventbooking.com", "admin123");
        String adminToken = adminLogin.getBody().get("token").toString();
        ResponseEntity<List<Map<String, Object>>> categories = http.exchange(
            "/api/categories", HttpMethod.GET, null, new ParameterizedTypeReference<>() {});
        long categoryId = ((Number) categories.getBody().get(0).get("id")).longValue();
        Map<String, Object> invalidEventRequest = new HashMap<>(eventRequest("Invalid organizer event", categoryId));
        invalidEventRequest.remove("capacity");
        ResponseEntity<Map<String, Object>> invalidOrganizerEvent = http.exchange(
            "/api/organizer/events", HttpMethod.POST,
            new HttpEntity<>(invalidEventRequest, bearer(organizerToken)), new ParameterizedTypeReference<>() {});
        assertThat(invalidOrganizerEvent.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        Map<String, Object> organizerEventRequest = eventRequest("Organizer-" + UUID.randomUUID(), categoryId);
        ResponseEntity<Map<String, Object>> organizerEvent = http.exchange(
            "/api/organizer/events", HttpMethod.POST,
            new HttpEntity<>(organizerEventRequest, bearer(organizerToken)), new ParameterizedTypeReference<>() {});
        assertThat(organizerEvent.getStatusCode()).isEqualTo(HttpStatus.OK);
        long organizerEventId = ((Number) organizerEvent.getBody().get("id")).longValue();

        ResponseEntity<Map<String, Object>> adminEvent = http.exchange(
            "/api/admin/events", HttpMethod.POST,
            new HttpEntity<>(eventRequest("Admin-" + UUID.randomUUID(), categoryId), bearer(adminToken)),
            new ParameterizedTypeReference<>() {});
        long adminEventId = ((Number) adminEvent.getBody().get("id")).longValue();

        ResponseEntity<List<Map<String, Object>>> myEvents = http.exchange(
            "/api/organizer/events", HttpMethod.GET,
            new HttpEntity<>(null, bearer(organizerToken)), new ParameterizedTypeReference<>() {});
        assertThat(myEvents.getBody()).extracting(event -> ((Number) event.get("id")).longValue())
            .contains(organizerEventId).doesNotContain(adminEventId);

        ResponseEntity<Map<String, Object>> cannotEditOtherEvent = http.exchange(
            "/api/organizer/events/" + adminEventId, HttpMethod.PUT,
            new HttpEntity<>(eventRequest("Attempted takeover", categoryId), bearer(organizerToken)),
            new ParameterizedTypeReference<>() {});
        assertThat(cannotEditOtherEvent.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ResponseEntity<Map<String, Object>> userRegistration = http.postForEntity(
            "/api/auth/register",
            Map.of("name", "regular", "email", UUID.randomUUID() + "@example.test", "password", "test-password"),
            (Class<Map<String, Object>>) (Class<?>) Map.class);
        ResponseEntity<Map<String, Object>> denied = http.exchange(
            "/api/organizer/events", HttpMethod.GET,
            new HttpEntity<>(null, bearer(userRegistration.getBody().get("token").toString())),
            new ParameterizedTypeReference<>() {});
        assertThat(denied.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private ResponseEntity<Map<String, Object>> login(String role, String email, String password) {
        return http.postForEntity(
            "/api/auth/login/" + role,
            Map.of("email", email, "password", password),
            (Class<Map<String, Object>>) (Class<?>) Map.class);
    }

    private Map<String, Object> eventRequest(String name, long categoryId) {
        return Map.of(
            "name", name,
            "description", "Organizer role test event",
            "venue", "Test venue",
            "eventDate", LocalDateTime.now().plusDays(14).withNano(0).toString(),
            "capacity", 10,
            "ticketPrice", 25,
            "categoryId", categoryId,
            "active", true
        );
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}

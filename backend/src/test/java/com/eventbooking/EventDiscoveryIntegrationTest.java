package com.eventbooking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("h2")
@AutoConfigureMockMvc
class EventDiscoveryIntegrationTest {
    @Autowired
    private TestRestTemplate http;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void backendRootRedirectsToFrontend() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("http://localhost:5173"));
    }

    @Test
    void h2ProfileSeedsThreeAdditionalDemoEvents() {
        ResponseEntity<List<Map<String, Object>>> response = http.exchange(
            "/api/events", HttpMethod.GET, null, new ParameterizedTypeReference<>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).extracting(event -> event.get("name"))
            .contains("AI & Robotics Expo", "City Cup Cricket Final", "Startup Founders Forum");
    }

    @Test
    void adminCreatedEventCanBeSearchedFilteredAndDeactivated() {
        ResponseEntity<Map<String, Object>> login = http.postForEntity(
            "/api/auth/login",
            Map.of("email", "admin@eventbooking.com", "password", "admin123"),
            (Class<Map<String, Object>>) (Class<?>) Map.class);
        String adminToken = login.getBody().get("token").toString();

        ResponseEntity<List<Map<String, Object>>> categories = http.exchange(
            "/api/categories", HttpMethod.GET, null, new ParameterizedTypeReference<>() {});
        long categoryId = ((Number) categories.getBody().get(0).get("id")).longValue();
        String uniqueName = "Search-" + UUID.randomUUID();
        LocalDateTime eventDate = LocalDateTime.now().plusDays(12).withNano(0);
        Map<String, Object> request = Map.of(
            "name", uniqueName,
            "description", "Integration test event",
            "venue", "Test Venue",
            "eventDate", eventDate.toString(),
            "capacity", 7,
            "ticketPrice", 25,
            "categoryId", categoryId,
            "active", true
        );
        ResponseEntity<Map<String, Object>> created = http.exchange(
            "/api/admin/events", HttpMethod.POST,
            new HttpEntity<>(request, bearer(adminToken)), new ParameterizedTypeReference<>() {});
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.OK);
        long eventId = ((Number) created.getBody().get("id")).longValue();

        ResponseEntity<List<Map<String, Object>>> search = http.exchange(
            "/api/events?search=" + uniqueName, HttpMethod.GET,
            null, new ParameterizedTypeReference<>() {});
        assertThat(search.getBody()).extracting(event -> event.get("name")).contains(uniqueName);

        ResponseEntity<List<Map<String, Object>>> dateFilter = http.exchange(
            "/api/events?categoryId=" + categoryId + "&date=" + LocalDate.from(eventDate),
            HttpMethod.GET, null, new ParameterizedTypeReference<>() {});
        assertThat(dateFilter.getBody()).extracting(event -> event.get("name")).contains(uniqueName);

        ResponseEntity<Void> deactivated = http.exchange(
            "/api/admin/events/" + eventId, HttpMethod.DELETE,
            new HttpEntity<>(null, bearer(adminToken)), Void.class);
        assertThat(deactivated.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<List<Map<String, Object>>> afterDeactivation = http.exchange(
            "/api/events?search=" + uniqueName, HttpMethod.GET,
            null, new ParameterizedTypeReference<>() {});
        assertThat(afterDeactivation.getBody()).isEmpty();
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}

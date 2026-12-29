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
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("h2")
class AdminManagementIntegrationTest {
    @Autowired
    private TestRestTemplate http;

    @Test
    void adminCanSignInWithEmailCaseAndWhitespaceVariations() {
        ResponseEntity<Map<String, Object>> adminLogin = http.postForEntity(
            "/api/auth/login/admin",
            Map.of("email", " ADMIN@EVENTBOOKING.COM ", "password", "admin123"),
            (Class<Map<String, Object>>) (Class<?>) Map.class);

        assertThat(adminLogin.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(adminLogin.getBody()).containsEntry("role", "ADMIN");
    }

    @Test
    void onlyAdminCanManageCategoriesAndDashboardIncludesEventBookingStats() {
        ResponseEntity<Map<String, Object>> userRegistration = http.postForEntity(
            "/api/auth/register",
            Map.of("name", "regular", "email", UUID.randomUUID() + "@example.test", "password", "test-password"),
            (Class<Map<String, Object>>) (Class<?>) Map.class);
        String userToken = userRegistration.getBody().get("token").toString();
        ResponseEntity<Map<String, Object>> denied = http.exchange(
            "/api/admin/categories",
            HttpMethod.POST,
            new HttpEntity<>(Map.of("name", "Not Allowed"), bearer(userToken)),
            new ParameterizedTypeReference<>() {});
        assertThat(denied.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        ResponseEntity<Map<String, Object>> adminLogin = http.postForEntity(
            "/api/auth/login",
            Map.of("email", "admin@eventbooking.com", "password", "admin123"),
            (Class<Map<String, Object>>) (Class<?>) Map.class);
        assertThat(adminLogin.getStatusCode()).isEqualTo(HttpStatus.OK);
        String adminToken = adminLogin.getBody().get("token").toString();

        ResponseEntity<List<Map<String, Object>>> adminEvents = http.exchange(
            "/api/admin/events", HttpMethod.GET,
            new HttpEntity<>(null, bearer(adminToken)), new ParameterizedTypeReference<>() {});
        assertThat(adminEvents.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(adminEvents.getBody()).isNotEmpty();
        ResponseEntity<Void> userEvents = http.exchange(
            "/api/admin/events", HttpMethod.GET,
            new HttpEntity<>(null, bearer(userToken)), Void.class);
        assertThat(userEvents.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        String categoryName = "Test-" + UUID.randomUUID();
        ResponseEntity<Map<String, Object>> created = http.exchange(
            "/api/admin/categories", HttpMethod.POST,
            new HttpEntity<>(Map.of("name", categoryName), bearer(adminToken)),
            new ParameterizedTypeReference<>() {});
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.OK);
        long categoryId = ((Number) created.getBody().get("id")).longValue();

        ResponseEntity<Map<String, Object>> updated = http.exchange(
            "/api/admin/categories/" + categoryId, HttpMethod.PUT,
            new HttpEntity<>(Map.of("name", categoryName + "-updated"), bearer(adminToken)),
            new ParameterizedTypeReference<>() {});
        assertThat(updated.getBody().get("name")).isEqualTo(categoryName + "-updated");

        ResponseEntity<Void> deleted = http.exchange(
            "/api/admin/categories/" + categoryId, HttpMethod.DELETE,
            new HttpEntity<>(null, bearer(adminToken)), Void.class);
        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.OK);

        String usedCategoryName = "Used-" + UUID.randomUUID();
        ResponseEntity<Map<String, Object>> usedCategory = http.exchange(
            "/api/admin/categories", HttpMethod.POST,
            new HttpEntity<>(Map.of("name", usedCategoryName), bearer(adminToken)),
            new ParameterizedTypeReference<>() {});
        long usedCategoryId = ((Number) usedCategory.getBody().get("id")).longValue();
        ResponseEntity<Map<String, Object>> createdEvent = http.exchange(
            "/api/admin/events", HttpMethod.POST,
            new HttpEntity<>(Map.of(
                "name", "Category use test",
                "description", "Protect used categories",
                "venue", "Test Venue",
                "eventDate", LocalDateTime.now().plusDays(10).withNano(0).toString(),
                "capacity", 5,
                "ticketPrice", 10,
                "categoryId", usedCategoryId,
                "active", true
            ), bearer(adminToken)),
            new ParameterizedTypeReference<>() {});
        assertThat(createdEvent.getStatusCode()).isEqualTo(HttpStatus.OK);
        ResponseEntity<Map<String, Object>> usedCategoryDelete = http.exchange(
            "/api/admin/categories/" + usedCategoryId, HttpMethod.DELETE,
            new HttpEntity<>(null, bearer(adminToken)), new ParameterizedTypeReference<>() {});
        assertThat(usedCategoryDelete.getStatusCode())
            .as("delete used category response: %s", usedCategoryDelete.getBody())
            .isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Map<String, Object>> dashboard = http.exchange(
            "/api/admin/dashboard", HttpMethod.GET,
            new HttpEntity<>(null, bearer(adminToken)),
            new ParameterizedTypeReference<>() {});
        assertThat(dashboard.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(dashboard.getBody()).containsKeys(
            "totalUsers", "totalEvents", "totalBookings", "confirmedBookings",
            "cancelledBookings", "upcomingEvents", "eventBookingStats");
        assertThat(((Number) dashboard.getBody().get("totalEvents")).longValue()).isPositive();
        assertThat((List<?>) dashboard.getBody().get("eventBookingStats")).isNotEmpty();
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}

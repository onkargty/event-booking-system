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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("h2")
class ContactMessageIntegrationTest {
    @Autowired
    private TestRestTemplate http;

    @Test
    void contactMessageIsSavedAndOnlyVisibleToAdmin() {
        Map<String, String> request = Map.of(
            "name", "Test Sender",
            "email", "sender@example.test",
            "topic", "booking",
            "message", "Please help with my booking."
        );
        ResponseEntity<Map<String, Object>> submitted = http.exchange(
            "/api/contact", HttpMethod.POST, new HttpEntity<>(request),
            new ParameterizedTypeReference<>() {});
        assertThat(submitted.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(submitted.getBody()).containsKey("id");
        assertThat(submitted.getBody().get("message")).asString().contains("no email has been sent");

        ResponseEntity<String> anonymousRead = http.getForEntity("/api/admin/contact-messages", String.class);
        assertThat(anonymousRead.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        ResponseEntity<Map<String, Object>> adminLogin = http.postForEntity(
            "/api/auth/login", Map.of("email", "admin@eventbooking.com", "password", "admin123"),
            (Class<Map<String, Object>>) (Class<?>) Map.class);
        String token = adminLogin.getBody().get("token").toString();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<List<Map<String, Object>>> adminRead = http.exchange(
            "/api/admin/contact-messages", HttpMethod.GET,
            new HttpEntity<>(null, headers), new ParameterizedTypeReference<>() {});

        assertThat(adminRead.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(adminRead.getBody()).anySatisfy(message -> {
            assertThat(message).containsEntry("name", "Test Sender");
            assertThat(message).containsEntry("email", "sender@example.test");
            assertThat(message).containsEntry("topic", "booking");
            assertThat(message).containsEntry("message", "Please help with my booking.");
        });
    }

    @Test
    void contactSubmissionRejectsUnknownTopics() {
        ResponseEntity<String> response = http.postForEntity(
            "/api/contact",
            Map.of(
                "name", "Test Sender",
                "email", "sender@example.test",
                "topic", "not-a-topic",
                "message", "Test"
            ),
            String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}

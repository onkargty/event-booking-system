package com.eventbooking.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.net.URI;

@RestController
public class HomeController {
    private final URI frontendUri;

    public HomeController(@Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) {
        this.frontendUri = URI.create(frontendUrl);
    }

    @GetMapping(path = {"", "/"})
    public ResponseEntity<Void> home() {
        return ResponseEntity.status(HttpStatus.FOUND).location(frontendUri).build();
    }
}

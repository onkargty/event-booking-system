package com.eventbooking.controller;

import com.eventbooking.dto.AuthDtos.*;
import com.eventbooking.entity.AppUser;
import com.eventbooking.entity.Role;
import com.eventbooking.repository.UserRepository;
import com.eventbooking.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        AppUser user = new AppUser();
        user.setName(request.name());
        user.setEmail(email);
        user.setPassword(encoder.encode(request.password()));
        user.setRole(Role.USER);
        users.save(user);
        return new AuthResponse(jwt.generateToken(user.getEmail()), user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authenticate(request, null);
    }

    @PostMapping("/login/{role}")
    public AuthResponse loginAsRole(@PathVariable String role, @Valid @RequestBody LoginRequest request) {
        return authenticate(request, role);
    }

    private AuthResponse authenticate(LoginRequest request, String expectedRole) {
        AppUser user = users.findByEmailIgnoreCase(request.email())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!encoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        if (expectedRole != null && !user.getRole().name().equals(expectedRole.toUpperCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This account does not have the selected role");
        }
        return new AuthResponse(jwt.generateToken(user.getEmail()), user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }
}

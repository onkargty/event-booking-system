package com.eventbooking.dto;

import java.time.LocalDateTime;

public record ContactMessageResponse(Long id, LocalDateTime submittedAt, String message) {}

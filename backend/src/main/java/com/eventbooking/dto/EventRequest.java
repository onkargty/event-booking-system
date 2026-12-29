package com.eventbooking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventRequest(
    @NotBlank String name,
    String description,
    @NotBlank String venue,
    @NotNull @Future LocalDateTime eventDate,
    @NotNull @Positive Integer capacity,
    @NotNull @PositiveOrZero BigDecimal ticketPrice,
    @NotNull Long categoryId,
    String imageUrl,
    boolean active
) {}

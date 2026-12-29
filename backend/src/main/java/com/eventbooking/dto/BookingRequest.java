package com.eventbooking.dto;

import jakarta.validation.constraints.Positive;

public record BookingRequest(@Positive Integer quantity) {}

package com.fleetbooking.booking.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateBookingRequest(@NotNull Long vehicleId, @NotNull Long slotId, Instant scheduledTime) {}

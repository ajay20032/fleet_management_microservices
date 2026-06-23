package com.fleetbooking.booking.dto;

import com.fleetbooking.booking.entity.BookingStatus;

import java.time.Instant;

public record BookingStatusEvent(Long bookingId, BookingStatus status, Instant occurredAt) {}

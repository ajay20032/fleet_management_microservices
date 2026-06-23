package com.fleetbooking.booking.dto;

import com.fleetbooking.booking.entity.Booking;
import com.fleetbooking.booking.entity.BookingStatus;

import java.time.Instant;

public record BookingResponse(
        Long id,
        VehicleDto vehicle,
        SlotDto slot,
        BookingStatus status,
        Instant scheduledTime,
        Instant createdAt,
        Instant updatedAt
) {
    public static BookingResponse of(Booking booking, VehicleDto vehicle, SlotDto slot) {
        return new BookingResponse(
                booking.getId(),
                vehicle,
                slot,
                booking.getStatus(),
                booking.getScheduledTime(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }
}

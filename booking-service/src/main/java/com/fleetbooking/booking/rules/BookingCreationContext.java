package com.fleetbooking.booking.rules;

import com.fleetbooking.booking.dto.SlotDto;
import com.fleetbooking.booking.dto.VehicleDto;

public record BookingCreationContext(
        VehicleDto vehicle,
        SlotDto slot,
        boolean vehicleHasActiveBooking,
        boolean slotHasActiveBooking
) {}

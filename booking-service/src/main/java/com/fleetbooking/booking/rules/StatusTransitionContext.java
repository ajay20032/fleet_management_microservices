package com.fleetbooking.booking.rules;

import com.fleetbooking.booking.entity.BookingStatus;

public record StatusTransitionContext(BookingStatus from, BookingStatus to) {}

package com.fleetbooking.booking.rules.impl;

import com.fleetbooking.booking.rules.BookingCreationContext;
import com.fleetbooking.booking.rules.Rule;
import com.fleetbooking.booking.rules.RuleResult;
import org.springframework.stereotype.Component;

@Component
public class DuplicateActiveBookingRule implements Rule<BookingCreationContext> {

    @Override
    public RuleResult evaluate(BookingCreationContext context) {
        if (context.vehicleHasActiveBooking()) {
            return RuleResult.fail("Vehicle " + context.vehicle().plateNumber() + " already has an active booking");
        }
        if (context.slotHasActiveBooking()) {
            return RuleResult.fail("Slot " + context.slot().slotNumber() + " already has an active booking");
        }
        return RuleResult.pass();
    }

    @Override
    public int order() {
        return 20;
    }
}

package com.fleetbooking.booking.rules.impl;

import com.fleetbooking.booking.rules.BookingCreationContext;
import com.fleetbooking.booking.rules.Rule;
import com.fleetbooking.booking.rules.RuleResult;
import org.springframework.stereotype.Component;

@Component
public class SlotAvailabilityRule implements Rule<BookingCreationContext> {

    @Override
    public RuleResult evaluate(BookingCreationContext context) {
        if (!"AVAILABLE".equals(context.slot().status())) {
            return RuleResult.fail("Slot " + context.slot().slotNumber() + " is not available");
        }
        return RuleResult.pass();
    }

    @Override
    public int order() {
        return 10;
    }
}

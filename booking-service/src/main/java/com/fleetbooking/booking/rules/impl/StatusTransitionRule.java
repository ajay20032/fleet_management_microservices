package com.fleetbooking.booking.rules.impl;

import com.fleetbooking.booking.entity.BookingStatus;
import com.fleetbooking.booking.rules.Rule;
import com.fleetbooking.booking.rules.RuleResult;
import com.fleetbooking.booking.rules.StatusTransitionContext;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Component
public class StatusTransitionRule implements Rule<StatusTransitionContext> {

    private static final Map<BookingStatus, Set<BookingStatus>> ALLOWED = new EnumMap<>(BookingStatus.class);

    static {
        ALLOWED.put(BookingStatus.PENDING, EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.CANCELLED));
        ALLOWED.put(BookingStatus.CONFIRMED, EnumSet.of(BookingStatus.CHECKED_IN, BookingStatus.CANCELLED));
        ALLOWED.put(BookingStatus.CHECKED_IN, EnumSet.of(BookingStatus.CHECKED_OUT));
        ALLOWED.put(BookingStatus.CHECKED_OUT, EnumSet.noneOf(BookingStatus.class));
        ALLOWED.put(BookingStatus.CANCELLED, EnumSet.noneOf(BookingStatus.class));
    }

    @Override
    public RuleResult evaluate(StatusTransitionContext context) {
        Set<BookingStatus> allowedNext = ALLOWED.getOrDefault(context.from(), Set.of());
        if (!allowedNext.contains(context.to())) {
            return RuleResult.fail("Cannot move booking from " + context.from() + " to " + context.to());
        }
        return RuleResult.pass();
    }
}

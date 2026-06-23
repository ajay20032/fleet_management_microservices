package com.fleetbooking.booking.rules;

public interface Rule<T> {
    RuleResult evaluate(T context);

    default int order() {
        return 0;
    }
}

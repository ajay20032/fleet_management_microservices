package com.fleetbooking.booking.rules;

public record RuleResult(boolean passed, String message) {
    public static RuleResult pass() {
        return new RuleResult(true, "ok");
    }

    public static RuleResult fail(String message) {
        return new RuleResult(false, message);
    }
}

package com.fleetbooking.booking.rules;

import com.fleetbooking.booking.entity.BookingStatus;
import com.fleetbooking.booking.rules.impl.StatusTransitionRule;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StatusTransitionRuleTest {

    private final StatusTransitionRule rule = new StatusTransitionRule();

    @Test
    void allowsPendingToConfirmed() {
        RuleResult result = rule.evaluate(new StatusTransitionContext(BookingStatus.PENDING, BookingStatus.CONFIRMED));
        assertThat(result.passed()).isTrue();
    }

    @Test
    void rejectsPendingToCheckedOut() {
        RuleResult result = rule.evaluate(new StatusTransitionContext(BookingStatus.PENDING, BookingStatus.CHECKED_OUT));
        assertThat(result.passed()).isFalse();
    }

    @Test
    void rejectsTransitionsOutOfTerminalStates() {
        RuleResult result = rule.evaluate(new StatusTransitionContext(BookingStatus.CHECKED_OUT, BookingStatus.CONFIRMED));
        assertThat(result.passed()).isFalse();
    }
}

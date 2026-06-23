package com.fleetbooking.booking.rules;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class BookingCreationRuleEngine {

    private final List<Rule<BookingCreationContext>> rules;

    public BookingCreationRuleEngine(List<Rule<BookingCreationContext>> rules) {
        this.rules = rules.stream()
                .sorted(Comparator.comparingInt(Rule::order))
                .toList();
    }

    public RuleResult evaluate(BookingCreationContext context) {
        for (Rule<BookingCreationContext> rule : rules) {
            RuleResult result = rule.evaluate(context);
            if (!result.passed()) {
                return result;
            }
        }
        return RuleResult.pass();
    }
}

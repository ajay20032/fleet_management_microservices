package com.fleetbooking.booking.rules;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class StatusTransitionRuleEngine {

    private final List<Rule<StatusTransitionContext>> rules;

    public StatusTransitionRuleEngine(List<Rule<StatusTransitionContext>> rules) {
        this.rules = rules.stream()
                .sorted(Comparator.comparingInt(Rule::order))
                .toList();
    }

    public RuleResult evaluate(StatusTransitionContext context) {
        for (Rule<StatusTransitionContext> rule : rules) {
            RuleResult result = rule.evaluate(context);
            if (!result.passed()) {
                return result;
            }
        }
        return RuleResult.pass();
    }
}

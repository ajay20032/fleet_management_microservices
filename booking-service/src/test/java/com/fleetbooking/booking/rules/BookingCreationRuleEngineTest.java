package com.fleetbooking.booking.rules;

import com.fleetbooking.booking.dto.SlotDto;
import com.fleetbooking.booking.dto.VehicleDto;
import com.fleetbooking.booking.rules.impl.DuplicateActiveBookingRule;
import com.fleetbooking.booking.rules.impl.SlotAvailabilityRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookingCreationRuleEngineTest {

    private BookingCreationRuleEngine engine;

    @BeforeEach
    void setUp() {
        engine = new BookingCreationRuleEngine(List.of(
                new SlotAvailabilityRule(),
                new DuplicateActiveBookingRule()
        ));
    }

    @Test
    void rejectsBookingWhenSlotIsNotAvailable() {
        VehicleDto vehicle = new VehicleDto(1L, "MH12AB1234", "TRUCK", "Asha Patil");
        SlotDto slot = new SlotDto(1L, "North Yard", "A1", "OCCUPIED");

        RuleResult result = engine.evaluate(new BookingCreationContext(vehicle, slot, false, false));

        assertThat(result.passed()).isFalse();
        assertThat(result.message()).contains("not available");
    }

    @Test
    void rejectsBookingWhenVehicleAlreadyHasActiveBooking() {
        VehicleDto vehicle = new VehicleDto(1L, "MH12AB1234", "TRUCK", "Asha Patil");
        SlotDto slot = new SlotDto(1L, "North Yard", "A1", "AVAILABLE");

        RuleResult result = engine.evaluate(new BookingCreationContext(vehicle, slot, true, false));

        assertThat(result.passed()).isFalse();
        assertThat(result.message()).contains("already has an active booking");
    }

    @Test
    void acceptsBookingWhenSlotIsFreeAndNoActiveBookingsExist() {
        VehicleDto vehicle = new VehicleDto(1L, "MH12AB1234", "TRUCK", "Asha Patil");
        SlotDto slot = new SlotDto(1L, "North Yard", "A1", "AVAILABLE");

        RuleResult result = engine.evaluate(new BookingCreationContext(vehicle, slot, false, false));

        assertThat(result.passed()).isTrue();
    }
}

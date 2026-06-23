package com.fleetbooking.booking.service;

import com.fleetbooking.booking.audit.AuditMessage;
import com.fleetbooking.booking.audit.AuditPublisher;
import com.fleetbooking.booking.client.SlotClient;
import com.fleetbooking.booking.client.VehicleClient;
import com.fleetbooking.booking.dto.BookingResponse;
import com.fleetbooking.booking.dto.BookingStatusEvent;
import com.fleetbooking.booking.dto.CreateBookingRequest;
import com.fleetbooking.booking.dto.SlotDto;
import com.fleetbooking.booking.dto.SlotStatusUpdateRequest;
import com.fleetbooking.booking.dto.VehicleDto;
import com.fleetbooking.booking.entity.Booking;
import com.fleetbooking.booking.entity.BookingStatus;
import com.fleetbooking.booking.events.BookingEventPublisher;
import com.fleetbooking.booking.exception.ResourceNotFoundException;
import com.fleetbooking.booking.exception.RuleViolationException;
import com.fleetbooking.booking.repository.BookingRepository;
import com.fleetbooking.booking.rules.BookingCreationContext;
import com.fleetbooking.booking.rules.BookingCreationRuleEngine;
import com.fleetbooking.booking.rules.RuleResult;
import com.fleetbooking.booking.rules.StatusTransitionContext;
import com.fleetbooking.booking.rules.StatusTransitionRuleEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN);

    private final BookingRepository bookingRepository;
    private final VehicleClient vehicleClient;
    private final SlotClient slotClient;
    private final BookingCreationRuleEngine creationRuleEngine;
    private final StatusTransitionRuleEngine transitionRuleEngine;
    private final AuditPublisher auditPublisher;
    private final BookingEventPublisher streamPublisher;

    public BookingResponse create(CreateBookingRequest request, String actor) {
        VehicleDto vehicle = fetchVehicle(request.vehicleId());
        SlotDto slot = fetchSlot(request.slotId());

        boolean vehicleHasActiveBooking = bookingRepository
                .existsByVehicleIdAndStatusIn(vehicle.id(), ACTIVE_STATUSES);
        boolean slotHasActiveBooking = bookingRepository
                .existsBySlotIdAndStatusIn(slot.id(), ACTIVE_STATUSES);

        RuleResult result = creationRuleEngine.evaluate(
                new BookingCreationContext(vehicle, slot, vehicleHasActiveBooking, slotHasActiveBooking));
        if (!result.passed()) {
            throw new RuleViolationException(result.message());
        }

        Booking booking = new Booking();
        booking.setVehicleId(vehicle.id());
        booking.setSlotId(slot.id());
        booking.setStatus(BookingStatus.PENDING);
        booking.setScheduledTime(request.scheduledTime());
        booking = bookingRepository.save(booking);

        auditPublisher.publish(AuditMessage.of("Booking", booking.getId(), "CREATED", actor,
                null, BookingStatus.PENDING.name()));
        streamPublisher.publish(new BookingStatusEvent(booking.getId(), booking.getStatus(), booking.getUpdatedAt()));

        return BookingResponse.of(booking, vehicle, slot);
    }

    public BookingResponse updateStatus(Long bookingId, BookingStatus newStatus, String actor) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking " + bookingId + " not found"));

        BookingStatus previous = booking.getStatus();
        RuleResult result = transitionRuleEngine.evaluate(new StatusTransitionContext(previous, newStatus));
        if (!result.passed()) {
            throw new RuleViolationException(result.message());
        }

        booking.setStatus(newStatus);
        booking.touch();
        booking = bookingRepository.save(booking);

        String slotStatus = slotStatusFor(newStatus);
        SlotDto slot = slotStatus == null
                ? fetchSlot(booking.getSlotId())
                : slotClient.updateStatus(booking.getSlotId(), new SlotStatusUpdateRequest(slotStatus));
        VehicleDto vehicle = fetchVehicle(booking.getVehicleId());

        auditPublisher.publish(AuditMessage.of("Booking", booking.getId(), "STATUS_CHANGED", actor,
                previous.name(), newStatus.name()));
        streamPublisher.publish(new BookingStatusEvent(booking.getId(), newStatus, booking.getUpdatedAt()));

        return BookingResponse.of(booking, vehicle, slot);
    }

    @Transactional(readOnly = true)
    public BookingResponse get(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking " + id + " not found"));
        return BookingResponse.of(booking, fetchVehicle(booking.getVehicleId()), fetchSlot(booking.getSlotId()));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> list(BookingStatus status) {
        // Note: one remote call per booking per related service - fine at portfolio
        // scale, but the place a DataLoader/batching layer would go at higher volume.
        return bookingRepository.findAllFiltered(status).stream()
                .map(b -> BookingResponse.of(b, fetchVehicle(b.getVehicleId()), fetchSlot(b.getSlotId())))
                .toList();
    }

    private String slotStatusFor(BookingStatus bookingStatus) {
        return switch (bookingStatus) {
            case CONFIRMED, CHECKED_IN -> "OCCUPIED";
            case CHECKED_OUT, CANCELLED -> "AVAILABLE";
            default -> null; // PENDING leaves the slot as-is until confirmed
        };
    }

    private VehicleDto fetchVehicle(Long id) {
        return vehicleClient.getVehicle(id);
    }

    private SlotDto fetchSlot(Long id) {
        return slotClient.getSlot(id);
    }
}

package com.fleetbooking.booking.controller;

import com.fleetbooking.booking.dto.BookingResponse;
import com.fleetbooking.booking.dto.CreateBookingRequest;
import com.fleetbooking.booking.entity.BookingStatus;
import com.fleetbooking.booking.events.BookingEventPublisher;
import com.fleetbooking.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final BookingEventPublisher streamPublisher;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request,
                                   @RequestHeader(value = "X-Actor", defaultValue = "system") String actor) {
        return bookingService.create(request, actor);
    }

    @PatchMapping("/{id}/status")
    public BookingResponse updateStatus(@PathVariable Long id,
                                         @RequestParam BookingStatus status,
                                         @RequestHeader(value = "X-Actor", defaultValue = "system") String actor) {
        return bookingService.updateStatus(id, status, actor);
    }

    @GetMapping("/{id}")
    public BookingResponse getById(@PathVariable Long id) {
        return bookingService.get(id);
    }

    @GetMapping
    public List<BookingResponse> list(@RequestParam(required = false) BookingStatus status) {
        return bookingService.list(status);
    }

    @GetMapping(path = "/stream", produces = "text/event-stream")
    public SseEmitter stream() {
        return streamPublisher.subscribe();
    }
}

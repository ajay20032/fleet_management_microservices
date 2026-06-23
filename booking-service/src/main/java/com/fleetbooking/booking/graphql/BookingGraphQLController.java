package com.fleetbooking.booking.graphql;

import com.fleetbooking.booking.dto.BookingResponse;
import com.fleetbooking.booking.dto.CreateBookingRequest;
import com.fleetbooking.booking.entity.BookingStatus;
import com.fleetbooking.booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class BookingGraphQLController {

    private final BookingService bookingService;

    @QueryMapping
    public BookingResponse booking(@Argument Long id) {
        return bookingService.get(id);
    }

    @QueryMapping
    public List<BookingResponse> bookings(@Argument BookingStatus status) {
        return bookingService.list(status);
    }

    @MutationMapping
    public BookingResponse createBooking(@Argument("input") CreateBookingRequest input) {
        return bookingService.create(input, "graphql-client");
    }

    @MutationMapping
    public BookingResponse updateBookingStatus(@Argument Long id, @Argument BookingStatus status) {
        return bookingService.updateStatus(id, status, "graphql-client");
    }
}

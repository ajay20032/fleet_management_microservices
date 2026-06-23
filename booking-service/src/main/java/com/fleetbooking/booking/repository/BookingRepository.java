package com.fleetbooking.booking.repository;

import com.fleetbooking.booking.entity.Booking;
import com.fleetbooking.booking.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByVehicleIdAndStatusIn(Long vehicleId, List<BookingStatus> statuses);

    boolean existsBySlotIdAndStatusIn(Long slotId, List<BookingStatus> statuses);

    @Query("select b from Booking b where (:status is null or b.status = :status) order by b.createdAt desc")
    List<Booking> findAllFiltered(@Param("status") BookingStatus status);
}

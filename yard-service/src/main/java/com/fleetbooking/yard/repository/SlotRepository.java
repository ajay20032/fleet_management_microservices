package com.fleetbooking.yard.repository;

import com.fleetbooking.yard.entity.Slot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SlotRepository extends JpaRepository<Slot, Long> {
}

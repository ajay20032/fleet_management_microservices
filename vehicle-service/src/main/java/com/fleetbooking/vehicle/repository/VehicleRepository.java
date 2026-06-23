package com.fleetbooking.vehicle.repository;

import com.fleetbooking.vehicle.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // Fuzzy search using pg_trgm similarity - tolerant of typos in plate number
    @Query(value = """
            SELECT * FROM vehicle
            WHERE similarity(plate_number, :query) > 0.3
            ORDER BY similarity(plate_number, :query) DESC
            LIMIT 20
            """, nativeQuery = true)
    List<Vehicle> fuzzySearchByPlate(@Param("query") String query);
}

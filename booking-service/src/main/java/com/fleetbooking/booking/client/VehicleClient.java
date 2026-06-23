package com.fleetbooking.booking.client;

import com.fleetbooking.booking.dto.VehicleDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// "vehicle-service" is resolved through Eureka, not a hardcoded host:port
@FeignClient(name = "vehicle-service")
public interface VehicleClient {

    @GetMapping("/api/vehicles/{id}")
    VehicleDto getVehicle(@PathVariable("id") Long id);
}
